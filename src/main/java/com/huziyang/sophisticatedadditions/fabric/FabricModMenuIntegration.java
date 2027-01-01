package com.huziyang.sophisticatedadditions.fabric;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> new ConfigurationScreen(FabricLoader.getInstance().getModContainer(SophisticatedAdditions.MOD_ID).orElseThrow(), parent);
	}
}
