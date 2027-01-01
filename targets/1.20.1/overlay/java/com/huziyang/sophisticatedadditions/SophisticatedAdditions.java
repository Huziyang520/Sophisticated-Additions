package com.huziyang.sophisticatedadditions;

import com.huziyang.sophisticatedadditions.init.ModBlocks;
import com.huziyang.sophisticatedadditions.init.ModDataComponents;
import com.huziyang.sophisticatedadditions.init.ModItems;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherCapturePayload;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherReleasePayload;
import com.huziyang.sophisticatedadditions.upgrades.ModUpgrades;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SophisticatedAdditions {
	public static final String MOD_ID = "sophisticatedadditions";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private SophisticatedAdditions() {
	}

	public static void initializeCommon() {
		ModDataComponents.registerHandlers();
		ModBlocks.registerHandlers();
		ModItems.registerHandlers();
		ModUpgrades.registerContainers();
		MobCatcherReleasePayload.register();
		MobCatcherCapturePayload.register();
	}

	public static ResourceLocation id(String name) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
	}
}
