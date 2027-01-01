package com.huziyang.sophisticatedadditions.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public final class MobCatcherClientAnimations {
	private static final Map<Integer, CaptureAnimation> ANIMATIONS = new HashMap<>();

	private record CaptureAnimation(long startGameTime, int targetEntityId, int durationTicks) {
	}

	private MobCatcherClientAnimations() {
	}

	public static void start(int entityId, int targetEntityId, int durationTicks) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null) {
			return;
		}
		ANIMATIONS.put(entityId, new CaptureAnimation(minecraft.level.getGameTime(), targetEntityId, Math.max(1, durationTicks)));
	}

	public static void apply(Entity entity, PoseStack poseStack, float partialTick) {
		if (ANIMATIONS.isEmpty()) {
			return;
		}
		CaptureAnimation animation = ANIMATIONS.get(entity.getId());
		if (animation == null) {
			return;
		}
		float rawProgress = (entity.level().getGameTime() - animation.startGameTime() + partialTick) / (float) animation.durationTicks();
		if (rawProgress > 1.25F) {
			ANIMATIONS.remove(entity.getId());
			return;
		}
		float progress = Math.max(0.0F, Math.min(1.0F, rawProgress));
		float eased = progress * progress * (3.0F - 2.0F * progress);
		float remaining = Math.max(0.001F, 1.0F - eased);
		Entity target = entity.level().getEntity(animation.targetEntityId());
		if (target == null) {
			return;
		}
		Vec3 targetPos = target.getPosition(partialTick);
		Vec3 entityPos = entity.getPosition(partialTick);
		double targetY = targetPos.y + target.getBbHeight() * 0.5D - entity.getBbHeight() * remaining * 0.5D;
		poseStack.translate(
				Mth.lerp(eased, entityPos.x, targetPos.x) - entityPos.x,
				Mth.lerp(eased, entityPos.y, targetY) - entityPos.y,
				Mth.lerp(eased, entityPos.z, targetPos.z) - entityPos.z);
		poseStack.scale(remaining, remaining, remaining);
	}
}
