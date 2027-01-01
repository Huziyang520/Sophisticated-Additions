package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherHelper;
import net.minecraft.world.item.ItemStack;
import io.github.fabricators_of_create.porting_lib.transfer.item.SlottedStackStorage;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.inventory.ItemStackKey;
import net.p3pp3rf1y.sophisticatedcore.util.InventorySorter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;
import java.util.Map;
import java.util.Set;

@Mixin(InventorySorter.class)
public abstract class InventorySorterMixin {
	private static final String SORT_HANDLER = "sortHandler(Lio/github/fabricators_of_create/porting_lib/transfer/item/SlottedStackStorage;Ljava/util/Comparator;Ljava/util/Set;)V";

	@Inject(method = SORT_HANDLER, at = @At("HEAD"), remap = false)
	private static void sophisticatedAdditions$beginSkipCapturedMobSlots(SlottedStackStorage handler,
			Comparator<? super Map.Entry<ItemStackKey, Integer>> comparator, Set<Integer> noSortSlots, CallbackInfo ci) {
		if (handler instanceof InventoryHandler inventoryHandler) {
			MobCatcherHelper.beginSortSkippingOccupiedSlots(((InventoryHandlerAccessor) inventoryHandler).sophisticatedAdditions$getStorageWrapper());
		}
	}

	@Inject(method = SORT_HANDLER, at = @At("RETURN"), remap = false)
	private static void sophisticatedAdditions$endSkipCapturedMobSlots(SlottedStackStorage handler,
			Comparator<? super Map.Entry<ItemStackKey, Integer>> comparator, Set<Integer> noSortSlots, CallbackInfo ci) {
		MobCatcherHelper.endSortSkippingOccupiedSlots();
	}
}
