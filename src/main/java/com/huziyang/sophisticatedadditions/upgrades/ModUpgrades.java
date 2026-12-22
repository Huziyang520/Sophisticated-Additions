package com.huziyang.sophisticatedadditions.upgrades;

import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeContainer;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeWrapper;
import com.huziyang.sophisticatedadditions.init.ModItems;
import com.huziyang.sophisticatedadditions.sleeping.SleepingUpgradeContainer;
import com.huziyang.sophisticatedadditions.sleeping.SleepingUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

public final class ModUpgrades {
	public static final UpgradeContainerType<AlchemyUpgradeWrapper, AlchemyUpgradeContainer> ALCHEMY_TYPE = new UpgradeContainerType<>(AlchemyUpgradeContainer::new);
	public static final UpgradeContainerType<SleepingUpgradeWrapper, SleepingUpgradeContainer> SLEEPING_TYPE = new UpgradeContainerType<>(SleepingUpgradeContainer::new);

	private ModUpgrades() {
	}

	public static void registerContainers() {
		UpgradeContainerRegistry.register(ModItems.ALCHEMY_UPGRADE.getId(), ALCHEMY_TYPE);
		UpgradeContainerRegistry.register(ModItems.ADVANCED_ALCHEMY_UPGRADE.getId(), ALCHEMY_TYPE);
		UpgradeContainerRegistry.register(ModItems.SLEEPING_UPGRADE.getId(), SLEEPING_TYPE);
	}
}
