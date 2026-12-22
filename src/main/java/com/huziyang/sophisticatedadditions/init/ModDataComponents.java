package com.huziyang.sophisticatedadditions.init;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.CustomData;
import net.p3pp3rf1y.sophisticatedcore.platform.DeferredRegister;

import java.util.function.Supplier;

public class ModDataComponents {
	private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, SophisticatedAdditions.MOD_ID);

	public static final Supplier<DataComponentType<CustomData>> STATE = COMPONENTS.register("state",
			() -> new DataComponentType.Builder<CustomData>().persistent(CustomData.CODEC).networkSynchronized(CustomData.STREAM_CODEC).build());

	private ModDataComponents() {
	}

	public static void registerHandlers() {
		COMPONENTS.register();
	}
}
