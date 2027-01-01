package com.huziyang.sophisticatedadditions.sleeping;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (player.isShiftKeyDown()) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			BlockPos other = pos.relative(getConnectedDirection(state));
			BlockPos foot = state.getValue(BedBlock.PART) == BedPart.FOOT ? pos : other;
			if (!SleepingUpgradeHelper.onPickedUp(player, level, foot)) {
				player.displayClientMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_not_owner"), true);
				return InteractionResult.SUCCESS;
			}
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
			if (level.getBlockState(other).is(this)) {
				level.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
			}
			return InteractionResult.SUCCESS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		BlockPos headPos = state.getValue(BedBlock.PART) == BedPart.HEAD
				? pos : pos.relative(state.getValue(HorizontalDirectionalBlock.FACING));
		BlockState headState = level.getBlockState(headPos);
		if (!headState.is(this) || headState.getValue(BedBlock.PART) != BedPart.HEAD) {
			return InteractionResult.CONSUME;
		}
		if (headState.getValue(BedBlock.OCCUPIED)) {
			player.displayClientMessage(Component.translatable("block.minecraft.bed.occupied"), true);
			return InteractionResult.SUCCESS;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			ResourceKey<Level> prevDim = serverPlayer.getRespawnDimension();
			BlockPos prevPos = serverPlayer.getRespawnPosition();
			float prevAngle = serverPlayer.getRespawnAngle();
			boolean prevForced = serverPlayer.isRespawnForced();
			serverPlayer.setRespawnPosition(level.dimension(), headPos, player.getYRot(), prevForced, false);
			try {
				serverPlayer.startSleepInBed(headPos).ifLeft(problem -> {
					Component failure = problem.getMessage();
					if (failure != null) {
						player.displayClientMessage(failure, true);
					}
				});
			} finally {
				serverPlayer.setRespawnPosition(prevDim, prevPos, prevAngle, prevForced, false);
			}
		} else {
			player.startSleepInBed(headPos);
		}
		return InteractionResult.SUCCESS;
	}
}
