package com.huziyang.sophisticatedadditions.init;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyFilterEntry;
import com.huziyang.sophisticatedadditions.mobcatcher.CapturedMob;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.CustomData;
import net.p3pp3rf1y.sophisticatedcore.platform.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public class ModDataComponents {
	private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, SophisticatedAdditions.MOD_ID);

	public static final Supplier<DataComponentType<CustomData>> STATE = COMPONENTS.register("state",
			() -> new DataComponentType.Builder<CustomData>().persistent(CustomData.CODEC).networkSynchronized(CustomData.STREAM_CODEC).build());

	public static final Supplier<DataComponentType<List<AlchemyFilterEntry>>> ALCHEMY_FILTERS = COMPONENTS.register("alchemy_filters",
			() -> new DataComponentType.Builder<List<AlchemyFilterEntry>>().persistent(AlchemyFilterEntry.LIST_CODEC).networkSynchronized(AlchemyFilterEntry.LIST_STREAM_CODEC).build());

	public static final Supplier<DataComponentType<List<CapturedMob>>> MOB_CATCHER_CAPTURED = COMPONENTS.register("mob_catcher_captured",
			() -> new DataComponentType.Builder<List<CapturedMob>>().persistent(CapturedMob.LIST_CODEC).networkSynchronized(CapturedMob.LIST_STREAM_CODEC).build());

	public static final Supplier<DataComponentType<Boolean>> ALCHEMY_MATCH_ALL = COMPONENTS.register("alchemy_match_all",
			() -> new DataComponentType.Builder<Boolean>().persistent(com.mojang.serialization.Codec.BOOL).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL).build());

	public static final Supplier<DataComponentType<Boolean>> ALCHEMY_MATCH_DURATION = COMPONENTS.register("alchemy_match_duration",
			() -> new DataComponentType.Builder<Boolean>().persistent(com.mojang.serialization.Codec.BOOL).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL).build());

	public static final Supplier<DataComponentType<Boolean>> ALCHEMY_MATCH_AMPLIFIER = COMPONENTS.register("alchemy_match_amplifier",
			() -> new DataComponentType.Builder<Boolean>().persistent(com.mojang.serialization.Codec.BOOL).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL).build());

	public static final Supplier<DataComponentType<String>> ALCHEMY_ENTITY_MATCH = COMPONENTS.register("alchemy_entity_match",
			() -> new DataComponentType.Builder<String>().persistent(com.mojang.serialization.Codec.STRING).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8).build());

	private ModDataComponents() {
	}

	public static void registerHandlers() {
		COMPONENTS.register();
	}
}
