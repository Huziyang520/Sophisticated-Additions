package com.huziyang.sophisticatedadditions.mixin;

import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(StorageContainerMenuBase.class)
public interface SlotAccessMenuInvoker {
	@Invoker(value = "sendAdditionalSlotInfo", remap = false)
	void sophisticatedAdditions$sendAdditionalSlotInfo();
}
