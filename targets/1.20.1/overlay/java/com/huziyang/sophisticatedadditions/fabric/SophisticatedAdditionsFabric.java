package com.huziyang.sophisticatedadditions.fabric;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.init.ModItems;
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.config.ModConfig;

public class SophisticatedAdditionsFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		ForgeConfigRegistry.INSTANCE.register(SophisticatedAdditions.MOD_ID, ModConfig.Type.SERVER, Config.SPEC);
		SophisticatedAdditions.initializeCommon();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, SophisticatedAdditions.id("main"), FabricItemGroup.builder()
				.icon(() -> new ItemStack(ModItems.ALCHEMY_UPGRADE.get()))
				.title(Component.translatable("itemGroup.sophisticatedadditions"))
				.displayItems((params, output) -> ModItems.creativeTabItems().forEach(item -> output.accept(new ItemStack(item))))
				.build());
		FabricEvents.register();
	}
}
