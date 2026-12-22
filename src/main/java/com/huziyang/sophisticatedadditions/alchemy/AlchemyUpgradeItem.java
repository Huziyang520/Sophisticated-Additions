package com.huziyang.sophisticatedadditions.alchemy;

import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import java.util.List;

public class AlchemyUpgradeItem extends UpgradeItemBase<AlchemyUpgradeWrapper> {
	public static final UpgradeType<AlchemyUpgradeWrapper> TYPE = new UpgradeType<>(AlchemyUpgradeWrapper::new);
	private final boolean advanced;
	private final int filterSlotCount;

	public AlchemyUpgradeItem(IUpgradeCountLimitConfig limitConfig, boolean advanced, int filterSlotCount) {
		super(limitConfig);
		this.advanced = advanced;
		this.filterSlotCount = filterSlotCount;
	}

	public boolean isAdvanced() {
		return advanced;
	}

	public int getFilterSlotCount() {
		return filterSlotCount;
	}

	@Override
	public UpgradeType<AlchemyUpgradeWrapper> getType() {
		return TYPE;
	}

	@Override
	public List<UpgradeConflictDefinition> getUpgradeConflicts() {
		return List.of();
	}
}
