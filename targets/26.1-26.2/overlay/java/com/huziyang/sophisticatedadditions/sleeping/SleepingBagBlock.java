package com.huziyang.sophisticatedadditions.sleeping;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SleepingBagBlock extends BedBlock {
	private static final VoxelShape SHAPE = box(0, 0, 0, 16, 2, 16);

	public SleepingBagBlock(Properties properties) {
		super(DyeColor.CYAN, properties);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return null;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (player.isShiftKeyDown()) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			BlockPos other = pos.relative(getConnectedDirection(state));
			BlockPos foot = state.getValue(BedBlock.PART) == BedPart.FOOT ? pos : other;
			if (!SleepingUpgradeHelper.onPickedUp(player, level, foot)) {
				player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_not_owner"));
				return InteractionResult.SUCCESS_SERVER;
			}
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
			if (level.getBlockState(other).is(this)) {
				level.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
			}
			return InteractionResult.SUCCESS_SERVER;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS_SERVER;
		}
		BlockPos headPos = state.getValue(BedBlock.PART) == BedPart.HEAD
				? pos : pos.relative(state.getValue(HorizontalDirectionalBlock.FACING));
		BlockState headState = level.getBlockState(headPos);
		if (!headState.is(this) || headState.getValue(BedBlock.PART) != BedPart.HEAD) {
			return InteractionResult.CONSUME;
		}
		BedRule rule = level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, headPos);
		if (rule.explodes()) {
			rule.errorMessage().ifPresent(player::sendOverlayMessage);
			destroyBag(level, headPos, headState);
			return InteractionResult.SUCCESS_SERVER;
		}
		if (headState.getValue(BedBlock.OCCUPIED)) {
			player.sendOverlayMessage(Component.translatable("block.minecraft.bed.occupied"));
			return InteractionResult.SUCCESS_SERVER;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			ServerPlayer.RespawnConfig prevConfig = serverPlayer.getRespawnConfig();
			serverPlayer.setRespawnPosition(new ServerPlayer.RespawnConfig(
					LevelData.RespawnData.of(level.dimension(), headPos, player.getYRot(), player.getXRot()), false), false);
			try {
				serverPlayer.startSleepInBed(headPos).ifLeft(problem -> {
					Component failure = problem.message();
					if (failure != null) {
						player.sendOverlayMessage(failure);
					}
				});
			} finally {
				serverPlayer.setRespawnPosition(prevConfig, false);
			}
		} else {
			player.startSleepInBed(headPos);
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	private void destroyBag(Level level, BlockPos headPos, BlockState headState) {
		BlockPos footPos = headPos.relative(getConnectedDirection(headState));
		level.setBlock(headPos, Blocks.AIR.defaultBlockState(), 3);
		if (level.getBlockState(footPos).is(this)) {
			level.setBlock(footPos, Blocks.AIR.defaultBlockState(), 3);
		}
	}
}
