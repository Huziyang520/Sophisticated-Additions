package com.huziyang.sophisticatedadditions.sleeping;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeSlotChangeResult;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import java.util.List;
import java.util.Set;

public class SleepingUpgradeItem extends UpgradeItemBase<SleepingUpgradeWrapper> {
	public static final UpgradeType<SleepingUpgradeWrapper> TYPE = new UpgradeType<>(SleepingUpgradeWrapper::new);

	public SleepingUpgradeItem(IUpgradeCountLimitConfig limitConfig) {
		super(limitConfig);
	}

	@Override
	public UpgradeType<SleepingUpgradeWrapper> getType() {
		return TYPE;
	}

	@Override
	public List<UpgradeConflictDefinition> getUpgradeConflicts() {
		return List.of(new UpgradeConflictDefinition(item -> item instanceof SleepingUpgradeItem, 0,
				Component.translatable("gui.sophisticatedadditions.status.sleeping_only_one_allowed")));
	}

	@Override
	public UpgradeSlotChangeResult canRemoveUpgradeFrom(IStorageWrapper storageWrapper, boolean isClientSide) {
		for (SleepingUpgradeWrapper wrapper : storageWrapper.getUpgradeHandler().getTypeWrappers(TYPE)) {
			if (wrapper.isBagPresentInWorld()) {
				return new UpgradeSlotChangeResult.Fail(Component.translatable("gui.sophisticatedadditions.status.sleeping_remove_deployed"), Set.of(), Set.of(), Set.of());
			}
			wrapper.clearBag();
		}
		return new UpgradeSlotChangeResult.Success();
	}

	@Override
	public UpgradeSlotChangeResult canSwapUpgradeFor(ItemStack upgradeStackToPut, int upgradeSlot, IStorageWrapper storageWrapper, boolean isClientSide) {
		UpgradeSlotChangeResult removalCheck = canRemoveUpgradeFrom(storageWrapper, isClientSide);
		if (!removalCheck.isSuccessful()) {
			return removalCheck;
		}
		return super.canSwapUpgradeFor(upgradeStackToPut, upgradeSlot, storageWrapper, isClientSide);
	}
}
