package com.huziyang.sophisticatedadditions.mixin;

import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(InventoryHandler.class)
public interface InventoryHandlerAccessor {
	@Accessor(value = "storageWrapper", remap = false)
	IStorageWrapper sophisticatedAdditions$getStorageWrapper();
}
