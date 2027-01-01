package com.huziyang.sophisticatedadditions.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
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

	public static void apply(Entity entity, EntityRenderState state, float partialTick) {
		if (ANIMATIONS.isEmpty() || state == null) {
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
		float renderScale = 1.0F;
		if (state instanceof LivingEntityRenderState livingState) {
			livingState.scale *= remaining;
			renderScale = livingState.scale;
		}
		Entity target = entity.level().getEntity(animation.targetEntityId());
		if (target == null) {
			return;
		}
		Vec3 targetPos = target.getPosition(partialTick);
		double targetY = targetPos.y + target.getBbHeight() * 0.5D - entity.getBbHeight() * renderScale * 0.5D;
		state.x = Mth.lerp(eased, state.x, targetPos.x);
		state.y = Mth.lerp(eased, state.y, targetY);
		state.z = Mth.lerp(eased, state.z, targetPos.z);
	}
}
