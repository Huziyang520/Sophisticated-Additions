package com.huziyang.sophisticatedadditions.fabric;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class FabricModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> openConfigScreen(parent);
	}

	private static Screen openConfigScreen(Screen parent) {
		try {
			Class<?> screenClass = Class.forName("net.neoforged.neoforge.client.gui.ConfigurationScreen");
			MethodHandle constructor = MethodHandles.publicLookup().findConstructor(screenClass,
					MethodType.methodType(void.class, String.class, Screen.class));
			return (Screen) constructor.invokeWithArguments(SophisticatedAdditions.MOD_ID, parent);
		} catch (Throwable e) {
			throw new IllegalStateException("Unable to open configuration screen", e);
		}
	}
}
