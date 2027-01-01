package com.huziyang.sophisticatedadditions.init;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyFilterEntry;
import com.huziyang.sophisticatedadditions.mobcatcher.CapturedMob;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.CustomData;

import java.util.List;
import java.util.function.Supplier;

public class ModDataComponents {
	private static <T> Supplier<DataComponentType<T>> register(String name, Supplier<DataComponentType<T>> factory) {
		DataComponentType<T> type = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, SophisticatedAdditions.id(name), factory.get());
		return () -> type;
	}

	public static final Supplier<DataComponentType<CustomData>> STATE = register("state",
			() -> new DataComponentType.Builder<CustomData>().persistent(CustomData.CODEC).networkSynchronized(CustomData.STREAM_CODEC).build());

	public static final Supplier<DataComponentType<List<AlchemyFilterEntry>>> ALCHEMY_FILTERS = register("alchemy_filters",
			() -> new DataComponentType.Builder<List<AlchemyFilterEntry>>().persistent(AlchemyFilterEntry.LIST_CODEC).networkSynchronized(AlchemyFilterEntry.LIST_STREAM_CODEC).build());

	public static final Supplier<DataComponentType<List<CapturedMob>>> MOB_CATCHER_CAPTURED = register("mob_catcher_captured",
			() -> new DataComponentType.Builder<List<CapturedMob>>().persistent(CapturedMob.LIST_CODEC).networkSynchronized(CapturedMob.LIST_STREAM_CODEC).build());

	public static final Supplier<DataComponentType<Boolean>> ALCHEMY_MATCH_ALL = register("alchemy_match_all",
			() -> new DataComponentType.Builder<Boolean>().persistent(com.mojang.serialization.Codec.BOOL).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL).build());

	public static final Supplier<DataComponentType<Boolean>> ALCHEMY_MATCH_DURATION = register("alchemy_match_duration",
			() -> new DataComponentType.Builder<Boolean>().persistent(com.mojang.serialization.Codec.BOOL).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL).build());

	public static final Supplier<DataComponentType<Boolean>> ALCHEMY_MATCH_AMPLIFIER = register("alchemy_match_amplifier",
			() -> new DataComponentType.Builder<Boolean>().persistent(com.mojang.serialization.Codec.BOOL).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL).build());

	public static final Supplier<DataComponentType<String>> ALCHEMY_ENTITY_MATCH = register("alchemy_entity_match",
			() -> new DataComponentType.Builder<String>().persistent(com.mojang.serialization.Codec.STRING).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8).build());

	private ModDataComponents() {
	}

	public static void registerHandlers() {
	}
}
