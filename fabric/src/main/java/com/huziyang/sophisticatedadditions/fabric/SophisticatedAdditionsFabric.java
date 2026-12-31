package com.huziyang.sophisticatedadditions.fabric;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.init.ModItems;
import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.platform.DeferredRegister;

import java.util.function.Supplier;

public class SophisticatedAdditionsFabric implements ModInitializer {
	private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SophisticatedAdditions.MOD_ID);
	public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ModItems.ALCHEMY_UPGRADE.get()))
			.title(Component.translatable("itemGroup.sophisticatedadditions"))
			.displayItems((params, output) -> ModItems.creativeTabItems().forEach(item -> output.accept(new ItemStack(item))))
			.build());

	@Override
	public void onInitialize() {
		ConfigRegistry.INSTANCE.register(SophisticatedAdditions.MOD_ID, ModConfig.Type.SYNCED, Config.SPEC);
		SophisticatedAdditions.initializeCommon();
		TABS.register();
		FabricEvents.register();
	}
}
