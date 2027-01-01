package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherHelper;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryHandler.class)
public abstract class InventoryHandlerMixin {
	@Shadow(remap = false)
	protected IStorageWrapper storageWrapper;

	@Inject(method = "isItemValid(ILnet/fabricmc/fabric/api/transfer/v1/item/ItemVariant;ILnet/minecraft/world/entity/player/Player;)Z", at = @At("HEAD"), cancellable = true)
	private void sophisticatedAdditions$rejectInsertIntoCapturedMobSlots(int slot, ItemVariant resource, int count, Player player, CallbackInfoReturnable<Boolean> cir) {
		if (storageWrapper != null && MobCatcherHelper.isSlotOccupiedByMob(storageWrapper, slot)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "isSlotAccessible(I)Z", at = @At("HEAD"), cancellable = true, remap = false)
	private void sophisticatedAdditions$skipCapturedMobSlotsDuringSort(int slot, CallbackInfoReturnable<Boolean> cir) {
		if (MobCatcherHelper.shouldSkipSlotDuringSort(slot)) {
			cir.setReturnValue(false);
		}
	}
}
