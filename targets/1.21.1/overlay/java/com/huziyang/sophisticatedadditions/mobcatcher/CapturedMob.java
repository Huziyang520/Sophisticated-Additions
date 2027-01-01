package com.huziyang.sophisticatedadditions.mobcatcher;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.UUID;

public record CapturedMob(UUID id, ResourceLocation entityType, CompoundTag entityTag, int slot, int width, int height, int cost,
		boolean hostile, String name, int currentHealth, int maxHealth) {
	public static final Codec<CapturedMob> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			UUIDUtil.CODEC.fieldOf("id").forGetter(CapturedMob::id),
			ResourceLocation.CODEC.fieldOf("entity_type").forGetter(CapturedMob::entityType),
			CompoundTag.CODEC.fieldOf("entity_tag").forGetter(CapturedMob::entityTag),
			Codec.INT.fieldOf("slot").forGetter(CapturedMob::slot),
			Codec.INT.fieldOf("width").forGetter(CapturedMob::width),
			Codec.INT.fieldOf("height").forGetter(CapturedMob::height),
			Codec.INT.fieldOf("cost").forGetter(CapturedMob::cost),
			Codec.BOOL.fieldOf("hostile").forGetter(CapturedMob::hostile),
			Codec.STRING.fieldOf("name").forGetter(CapturedMob::name),
			Codec.INT.fieldOf("current_health").forGetter(CapturedMob::currentHealth),
			Codec.INT.fieldOf("max_health").forGetter(CapturedMob::maxHealth)
	).apply(instance, CapturedMob::new));

	public static final Codec<List<CapturedMob>> LIST_CODEC = Codec.list(CODEC);

	public static final StreamCodec<RegistryFriendlyByteBuf, CapturedMob> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, CapturedMob::id,
			ResourceLocation.STREAM_CODEC, CapturedMob::entityType,
			ByteBufCodecs.COMPOUND_TAG, CapturedMob::entityTag,
			ByteBufCodecs.VAR_INT, CapturedMob::slot,
			ByteBufCodecs.VAR_INT, CapturedMob::width,
			ByteBufCodecs.VAR_INT, CapturedMob::height,
			ByteBufCodecs.VAR_INT, CapturedMob::cost,
			ByteBufCodecs.BOOL, CapturedMob::hostile,
			ByteBufCodecs.STRING_UTF8, CapturedMob::name,
			ByteBufCodecs.VAR_INT, CapturedMob::currentHealth,
			ByteBufCodecs.VAR_INT, CapturedMob::maxHealth,
			CapturedMob::new);

	public static final StreamCodec<RegistryFriendlyByteBuf, List<CapturedMob>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

	public boolean isInsideSlot(int inventorySlot, int columns) {
		int offsetCol = inventorySlot % columns - slot % columns;
		int offsetRow = inventorySlot / columns - slot / columns;
		return offsetCol >= 0 && offsetCol < width && offsetRow >= 0 && offsetRow < height;
	}
}
