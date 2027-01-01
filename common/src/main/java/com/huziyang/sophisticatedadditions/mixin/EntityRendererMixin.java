package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.client.MobCatcherClientAnimations;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
	private static final ThreadLocal<Float> SOPHISTICATEDADDITIONS$PARTIAL_TICK = new ThreadLocal<>();

	@Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("HEAD"))
	private static void sophisticatedAdditions$beginMobCaptureAnimation(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
		SOPHISTICATEDADDITIONS$PARTIAL_TICK.set(partialTick);
	}

	@Inject(method = "finalizeRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)V", at = @At("HEAD"))
	private void sophisticatedAdditions$applyMobCaptureAnimation(Entity entity, EntityRenderState state, CallbackInfo ci) {
		Float partialTick = SOPHISTICATEDADDITIONS$PARTIAL_TICK.get();
		if (partialTick != null) {
			MobCatcherClientAnimations.apply(entity, state, partialTick);
		}
	}

	@Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
	private static void sophisticatedAdditions$endMobCaptureAnimation(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
		SOPHISTICATEDADDITIONS$PARTIAL_TICK.remove();
	}
}
