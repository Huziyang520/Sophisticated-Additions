package com.huziyang.sophisticatedadditions.fabric;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

public final class FabricModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> openConfigScreen(parent);
	}

	private static Screen openConfigScreen(Screen parent) {
		try {
			Class<?> screenClass = Class.forName("net.neoforged.neoforge.client.gui.ConfigurationScreen");
			return (Screen) screenClass.getConstructor(String.class, Screen.class).newInstance(SophisticatedAdditions.MOD_ID, parent);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to open configuration screen", e);
		}
	}
}
