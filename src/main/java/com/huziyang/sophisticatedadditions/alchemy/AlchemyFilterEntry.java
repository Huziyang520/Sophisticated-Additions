package com.huziyang.sophisticatedadditions.alchemy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record AlchemyFilterEntry(ItemStack filter, AlchemyCondition condition, float value) {
	public static final Codec<AlchemyFilterEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			ItemStack.OPTIONAL_CODEC.orElse(ItemStack.EMPTY).fieldOf("filter").forGetter(AlchemyFilterEntry::filter),
			Codec.STRING.fieldOf("condition").forGetter(entry -> entry.condition().getSerializedName()),
			Codec.FLOAT.fieldOf("value").forGetter(AlchemyFilterEntry::value)
	).apply(instance, (filter, condition, value) -> new AlchemyFilterEntry(filter, AlchemyCondition.fromName(condition), value)));

	public static final Codec<List<AlchemyFilterEntry>> LIST_CODEC = Codec.list(CODEC);

	public static final StreamCodec<RegistryFriendlyByteBuf, AlchemyFilterEntry> STREAM_CODEC = StreamCodec.composite(
			ItemStack.OPTIONAL_STREAM_CODEC, AlchemyFilterEntry::filter,
			ByteBufCodecs.STRING_UTF8, entry -> entry.condition().getSerializedName(),
			ByteBufCodecs.FLOAT, AlchemyFilterEntry::value,
			(filter, condition, value) -> new AlchemyFilterEntry(filter, AlchemyCondition.fromName(condition), value));

	public static final StreamCodec<RegistryFriendlyByteBuf, List<AlchemyFilterEntry>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

	public AlchemyFilterEntry withFilter(ItemStack filter) {
		return new AlchemyFilterEntry(filter, condition, value);
	}

	public AlchemyFilterEntry withCondition(AlchemyCondition condition, float value) {
		return new AlchemyFilterEntry(filter, condition, value);
	}
}
