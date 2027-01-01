package com.huziyang.sophisticatedadditions.sleeping;

import com.huziyang.sophisticatedadditions.init.ModBlocks;
import com.huziyang.sophisticatedadditions.util.PlayerStorages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public final class SleepingUpgradeHelper {
	private SleepingUpgradeHelper() {
	}

	public static void handleGuiAction(Player player, SleepingUpgradeWrapper wrapper) {
		if (!(player.level() instanceof ServerLevel level)) {
			return;
		}
		if (wrapper.hasBag()) {
			if (wrapper.isBagPresentInWorld()) {
				removeBag(level, wrapper);
				wrapper.clearBag();
				player.displayClientMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_picked_up"), true);
				return;
			}
			wrapper.clearBag();
		}
		if (tryPlaceAround(level, player, wrapper)) {
			player.displayClientMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_deployed"), true);
		} else {
			player.displayClientMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_no_space"), true);
		}
	}

	public static boolean canDeployNow(Player player) {
		for (SleepingUpgradeWrapper wrapper : PlayerStorages.upgrades(player, SleepingUpgradeWrapper.class)) {
			if (wrapper.isKeyInteractionEnabled() && (!wrapper.hasBag() || !wrapper.isBagPresentInWorld())) {
				return true;
			}
		}
		return false;
	}

	public static boolean tryDeployAt(ServerLevel level, Player player, BlockPos foot) {
		Direction facing = player.getDirection();
		BlockPos head = foot.relative(facing);
		for (SleepingUpgradeWrapper wrapper : PlayerStorages.upgrades(player, SleepingUpgradeWrapper.class)) {
			if (!wrapper.isKeyInteractionEnabled()) {
				continue;
			}
			if (wrapper.hasBag()) {
				if (wrapper.isBagPresentInWorld()) {
					continue;
				}
				wrapper.clearBag();
			}
			if (!canReplace(level, foot) || !canReplace(level, head)) {
				player.displayClientMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_no_space"), true);
				return true;
			}
			place(level, foot, facing, wrapper);
			player.displayClientMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_deployed"), true);
			return true;
		}
		return false;
	}

	public static boolean onPickedUp(Player player, Level level, BlockPos footPos) {
		for (SleepingUpgradeWrapper wrapper : PlayerStorages.upgrades(player, SleepingUpgradeWrapper.class)) {
			if (wrapper.hasBag() && wrapper.getBagPos().equals(footPos)
					&& wrapper.getBagDimension().equals(level.dimension().location().toString())) {
				wrapper.clearBag();
				player.displayClientMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_picked_up"), true);
				return true;
			}
		}
		return false;
	}

	private static boolean tryPlaceAround(ServerLevel level, Player player, SleepingUpgradeWrapper wrapper) {
		BlockPos base = player.blockPosition();
		Direction facing = player.getDirection();
		BlockPos[] candidates = {
				base.relative(facing), base.relative(facing.getOpposite()),
				base.relative(facing.getClockWise()), base.relative(facing.getCounterClockWise()),
				base.relative(facing).above(), base.above()
		};
		for (BlockPos foot : candidates) {
			BlockPos head = foot.relative(facing);
			if (!canReplace(level, foot) || !canReplace(level, head)) {
				continue;
			}
			place(level, foot, facing, wrapper);
			return true;
		}
		return false;
	}

	private static void place(ServerLevel level, BlockPos foot, Direction facing, SleepingUpgradeWrapper wrapper) {
		BlockState footState = ModBlocks.SLEEPING_BAG.get().defaultBlockState()
				.setValue(HorizontalDirectionalBlock.FACING, facing)
				.setValue(BedBlock.PART, BedPart.FOOT);
		BlockState headState = footState.setValue(BedBlock.PART, BedPart.HEAD);
		level.setBlock(foot, footState, Block.UPDATE_ALL);
		level.setBlock(foot.relative(facing), headState, Block.UPDATE_ALL);
		wrapper.setBag(level.dimension(), foot);
	}

	private static void removeBag(ServerLevel level, SleepingUpgradeWrapper wrapper) {
		BlockPos foot = wrapper.getBagPos();
		BlockState state = level.getBlockState(foot);
		if (state.is(ModBlocks.SLEEPING_BAG.get())) {
			BlockPos head = state.getValue(BedBlock.PART) == BedPart.FOOT
					? foot.relative(state.getValue(HorizontalDirectionalBlock.FACING)) : foot;
			level.setBlock(foot, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			if (level.getBlockState(head).is(ModBlocks.SLEEPING_BAG.get())) {
				level.setBlock(head, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
	}

	private static boolean canReplace(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.isAir() || state.canBeReplaced();
	}
}
