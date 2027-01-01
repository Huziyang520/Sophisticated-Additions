package com.huziyang.sophisticatedadditions.fabric;

import com.huziyang.sophisticatedadditions.init.ModBlocks;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherHelper;
import com.huziyang.sophisticatedadditions.sleeping.SleepingUpgradeHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

import javax.annotation.Nullable;

public final class FabricEvents {
	private FabricEvents() {
	}

	public static void register() {
		UseEntityCallback.EVENT.register(FabricEvents::onUseEntity);
		UseBlockCallback.EVENT.register(FabricEvents::onUseBlock);
		ServerTickEvents.END_LEVEL_TICK.register(MobCatcherHelper::tickCaptureAnimations);
	}

	private static InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hitResult) {
		if (entity instanceof EnderDragonPart part) {
			entity = part.parentMob;
		}
		if (!(entity instanceof LivingEntity living)) {
			return InteractionResult.PASS;
		}
		return MobCatcherHelper.tryCapture(player, hand, living);
	}

	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		if (!player.isShiftKeyDown() || player.isSpectator() || !player.getItemInHand(hand).isEmpty()) {
			return InteractionResult.PASS;
		}
		BlockPos clicked = hitResult.getBlockPos();
		if (level.getBlockState(clicked).is(ModBlocks.SLEEPING_BAG.get())) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.PASS;
		}
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.PASS;
		}
		BlockPos targetPos = clicked.relative(hitResult.getDirection());
		if (SleepingUpgradeHelper.canDeployNow(player)) {
			SleepingUpgradeHelper.tryDeployAt(serverLevel, player, targetPos);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}
}
