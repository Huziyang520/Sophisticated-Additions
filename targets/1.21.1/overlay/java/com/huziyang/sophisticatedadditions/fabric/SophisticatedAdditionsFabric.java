package com.huziyang.sophisticatedadditions.fabric;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.init.ModItems;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.config.ModConfig;

public class SophisticatedAdditionsFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		NeoForgeConfigRegistry.INSTANCE.register(SophisticatedAdditions.MOD_ID, ModConfig.Type.SERVER, Config.SPEC);
		SophisticatedAdditions.initializeCommon();
		Registry.register(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB, SophisticatedAdditions.id("main"), FabricItemGroup.builder()
				.icon(() -> new ItemStack(ModItems.ALCHEMY_UPGRADE.get()))
				.title(Component.translatable("itemGroup.sophisticatedadditions"))
				.displayItems((params, output) -> ModItems.creativeTabItems().forEach(item -> output.accept(new ItemStack(item))))
				.build());
		FabricEvents.register();
	}
}
