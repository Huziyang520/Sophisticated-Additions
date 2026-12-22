package com.huziyang.sophisticatedadditions;

import com.huziyang.sophisticatedadditions.init.ModBlocks;
import com.huziyang.sophisticatedadditions.init.ModDataComponents;
import com.huziyang.sophisticatedadditions.init.ModItems;
import com.huziyang.sophisticatedadditions.upgrades.ModUpgrades;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SophisticatedAdditions implements ModInitializer {
	public static final String MOD_ID = "sophisticatedadditions";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModDataComponents.registerHandlers();
		ModBlocks.registerHandlers();
		ModItems.registerHandlers();
		ModUpgrades.registerContainers();
		ModEvents.register();
	}

	public static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(MOD_ID, name);
	}
}
