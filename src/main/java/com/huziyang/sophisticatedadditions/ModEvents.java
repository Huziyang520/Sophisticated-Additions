package com.huziyang.sophisticatedadditions;

import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherHelper;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

import javax.annotation.Nullable;

public final class ModEvents {
	private ModEvents() {
	}

	public static void register() {
		UseEntityCallback.EVENT.register(ModEvents::onUseEntity);
	}

	private static InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hitResult) {
		if (!(entity instanceof LivingEntity living)) {
			return InteractionResult.PASS;
		}
		return MobCatcherHelper.tryCapture(player, hand, living);
	}
}
