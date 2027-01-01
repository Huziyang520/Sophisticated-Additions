package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherHelper;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.inventory.IItemHandlerSimpleInserter;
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
import java.util.function.BiPredicate;

@Mixin(InventorySorter.class)
public abstract class InventorySorterMixin {
	private static final String SORT_HANDLER = "sortHandler(Lnet/p3pp3rf1y/sophisticatedcore/inventory/IItemHandlerSimpleInserter;Ljava/util/Comparator;Ljava/util/Set;Ljava/util/Set;Ljava/util/function/BiPredicate;)V";

	@Inject(method = SORT_HANDLER, at = @At("HEAD"))
	private static void sophisticatedAdditions$beginSkipCapturedMobSlots(IItemHandlerSimpleInserter handler,
			Comparator<? super Map.Entry<ItemStackKey, Integer>> comparator, Set<Integer> noSortSlots,
			Set<Integer> memorizedSlots, BiPredicate<Integer, ItemStack> matchesMemorizedSlot, CallbackInfo ci) {
		if (handler instanceof InventoryHandler inventoryHandler) {
			MobCatcherHelper.beginSortSkippingOccupiedSlots(((InventoryHandlerAccessor) inventoryHandler).sophisticatedAdditions$getStorageWrapper());
		}
	}

	@Inject(method = SORT_HANDLER, at = @At("RETURN"))
	private static void sophisticatedAdditions$endSkipCapturedMobSlots(IItemHandlerSimpleInserter handler,
			Comparator<? super Map.Entry<ItemStackKey, Integer>> comparator, Set<Integer> noSortSlots,
			Set<Integer> memorizedSlots, BiPredicate<Integer, ItemStack> matchesMemorizedSlot, CallbackInfo ci) {
		MobCatcherHelper.endSortSkippingOccupiedSlots();
	}
}
