package com.huziyang.sophisticatedadditions.init;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.sleeping.SleepingBagBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.p3pp3rf1y.sophisticatedcore.platform.DeferredRegister;
import net.p3pp3rf1y.sophisticatedcore.platform.RegistryRegistrationContext;

import java.util.function.Supplier;

public class ModBlocks {
	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, SophisticatedAdditions.MOD_ID);

	public static final Supplier<SleepingBagBlock> SLEEPING_BAG = BLOCKS.register("sleeping_bag",
			() -> new SleepingBagBlock(RegistryRegistrationContext.blockProperties().strength(0.4F).noOcclusion()));

	private ModBlocks() {
	}

	public static void registerHandlers() {
		BLOCKS.register();
	}
}
