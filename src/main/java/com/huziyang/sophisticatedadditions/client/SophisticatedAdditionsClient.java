package com.huziyang.sophisticatedadditions.client;

import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeContainer;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeItem;
import com.huziyang.sophisticatedadditions.upgrades.ModUpgrades;
import net.fabricmc.api.ClientModInitializer;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;

public class SophisticatedAdditionsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		UpgradeGuiManager.IUpgradeSettingsFactory<AlchemyUpgradeContainer, AlchemyUpgradeTab> alchemyFactory = (container, position, screen) ->
				container.getUpgradeWrapper().getUpgradeStack().getItem() instanceof AlchemyUpgradeItem item && item.isAdvanced()
						? new AlchemyUpgradeTab.Advanced(container, position, screen)
						: new AlchemyUpgradeTab.Basic(container, position, screen);
		UpgradeGuiManager.registerTab(ModUpgrades.ALCHEMY_TYPE, alchemyFactory);
		UpgradeGuiManager.registerTab(ModUpgrades.SLEEPING_TYPE, (container, position, screen) -> new SleepingUpgradeTab(container, position, screen));
	}
}
