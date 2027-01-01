package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.client.MobCatcherClientAnimations;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
	@Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
	private void sophisticatedAdditions$applyMobCaptureAnimation(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
		MobCatcherClientAnimations.apply(entity, cir.getReturnValue(), partialTick);
	}
}
