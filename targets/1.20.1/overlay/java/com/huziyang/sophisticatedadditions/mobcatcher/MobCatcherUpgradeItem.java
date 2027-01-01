package com.huziyang.sophisticatedadditions.mobcatcher;

import com.huziyang.sophisticatedadditions.config.Config;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeSlotChangeResult;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import java.util.List;
import java.util.Set;

public class MobCatcherUpgradeItem extends UpgradeItemBase<MobCatcherUpgradeWrapper> {
	public static final UpgradeType<MobCatcherUpgradeWrapper> TYPE = new UpgradeType<>(MobCatcherUpgradeWrapper::new);
	private final boolean advanced;

	public MobCatcherUpgradeItem(IUpgradeCountLimitConfig limitConfig, boolean advanced) {
		super(limitConfig);
		this.advanced = advanced;
	}

	public boolean isAdvanced() {
		return advanced;
	}

	@Override
	public UpgradeType<MobCatcherUpgradeWrapper> getType() {
		return TYPE;
	}

	@Override
	public List<UpgradeConflictDefinition> getUpgradeConflicts() {
		return List.of(new UpgradeConflictDefinition(item -> item instanceof MobCatcherUpgradeItem, 0,
				Component.translatable("gui.sophisticatedadditions.status.mob_catcher_only_one_allowed")));
	}

	@Override
	public UpgradeSlotChangeResult canRemoveUpgradeFrom(IStorageWrapper storageWrapper, boolean isClientSide) {
		Set<Integer> occupiedSlots = MobCatcherHelper.getOccupiedSlots(storageWrapper);
		return occupiedSlots.isEmpty()
				? new UpgradeSlotChangeResult.Success()
				: new UpgradeSlotChangeResult.Fail(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_contains_mobs"),
						Set.of(), occupiedSlots, Set.of());
	}

	@Override
	public UpgradeSlotChangeResult canSwapUpgradeFor(ItemStack upgradeStackToPut, int upgradeSlot, IStorageWrapper storageWrapper, boolean isClientSide) {
		if (upgradeStackToPut.getItem() instanceof MobCatcherUpgradeItem item && item.isAdvanced()) {
			return new UpgradeSlotChangeResult.Success();
		}
		for (CapturedMob mob : MobCatcherHelper.getCapturedMobs(storageWrapper)) {
			if (mob.hostile() || mob.cost() > Config.MOB_CATCHER_BASIC_MAX_SLOT_COST.get()) {
				return new UpgradeSlotChangeResult.Fail(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_mobs_need_advanced"),
						Set.of(upgradeSlot), MobCatcherHelper.getOccupiedSlots(storageWrapper), Set.of());
			}
		}
		return super.canSwapUpgradeFor(upgradeStackToPut, upgradeSlot, storageWrapper, isClientSide);
	}
}
