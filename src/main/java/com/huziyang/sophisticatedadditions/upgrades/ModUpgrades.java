package com.huziyang.sophisticatedadditions.upgrades;

import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeContainer;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeWrapper;
import com.huziyang.sophisticatedadditions.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

public final class ModUpgrades {
	public static final UpgradeContainerType<AlchemyUpgradeWrapper, AlchemyUpgradeContainer> ALCHEMY_TYPE = new UpgradeContainerType<>(AlchemyUpgradeContainer::new);

	private ModUpgrades() {
	}

	public static void registerContainers() {
		UpgradeContainerRegistry.register(ModItems.ALCHEMY_UPGRADE.getId(), ALCHEMY_TYPE);
		UpgradeContainerRegistry.register(ModItems.ADVANCED_ALCHEMY_UPGRADE.getId(), ALCHEMY_TYPE);
	}
}
