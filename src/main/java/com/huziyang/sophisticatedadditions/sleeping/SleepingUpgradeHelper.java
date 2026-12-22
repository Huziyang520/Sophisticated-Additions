package com.huziyang.sophisticatedadditions.sleeping;

import com.huziyang.sophisticatedadditions.init.ModBlocks;
import com.huziyang.sophisticatedadditions.util.PlayerStorages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public final class SleepingUpgradeHelper {
	private SleepingUpgradeHelper() {
	}

	public static boolean tryDeploy(ServerLevel level, Player player, BlockPos pos) {
		for (SleepingUpgradeWrapper wrapper : PlayerStorages.upgrades(player, SleepingUpgradeWrapper.class)) {
			if (wrapper.hasBag()) {
				if (isAt(level, wrapper.getBagPos(), wrapper)) {
					continue;
				}
				wrapper.clearBag();
			}
			Direction facing = player.getDirection();
			BlockPos headPos = pos.relative(facing);
			if (!canReplace(level, pos) || !canReplace(level, headPos)) {
				continue;
			}
			BlockState foot = ModBlocks.SLEEPING_BAG.get().defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, facing)
					.setValue(AbstractBedBlock.PART, BedPart.FOOT);
			BlockState head = foot.setValue(AbstractBedBlock.PART, BedPart.HEAD);
			level.setBlock(pos, foot, Block.UPDATE_ALL);
			level.setBlock(headPos, head, Block.UPDATE_ALL);
			wrapper.setBag(level.dimension(), pos);
			player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_deployed"));
			return true;
		}
		player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_no_space"));
		return false;
	}

	public static boolean hasDeployable(Player player) {
		return !PlayerStorages.upgrades(player, SleepingUpgradeWrapper.class).isEmpty();
	}

	public static boolean canDeployNow(ServerLevel level, Player player) {
		for (SleepingUpgradeWrapper wrapper : PlayerStorages.upgrades(player, SleepingUpgradeWrapper.class)) {
			if (!wrapper.hasBag() || !isAt(level, wrapper.getBagPos(), wrapper)) {
				return true;
			}
		}
		return false;
	}

	public static boolean onPickedUp(Player player, Level level, BlockPos footPos) {
		for (SleepingUpgradeWrapper wrapper : PlayerStorages.upgrades(player, SleepingUpgradeWrapper.class)) {
			if (wrapper.hasBag() && wrapper.getBagPos().equals(footPos) && wrapper.getBagDimension().equals(level.dimension().identifier().toString())) {
				wrapper.clearBag();
				player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.sleeping_picked_up"));
				return true;
			}
		}
		return false;
	}

	private static boolean isAt(Level level, BlockPos pos, SleepingUpgradeWrapper wrapper) {
		return wrapper.getBagDimension().equals(level.dimension().identifier().toString()) && level.getBlockState(pos).is(ModBlocks.SLEEPING_BAG.get());
	}

	private static boolean canReplace(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.isAir() || state.canBeReplaced();
	}
}
