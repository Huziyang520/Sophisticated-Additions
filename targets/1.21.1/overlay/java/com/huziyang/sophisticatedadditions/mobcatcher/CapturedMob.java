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

	public static final StreamCodec<RegistryFriendlyByteBuf, CapturedMob> STREAM_CODEC = StreamCodec.of(
			(buf, mob) -> {
				UUIDUtil.STREAM_CODEC.encode(buf, mob.id());
				ResourceLocation.STREAM_CODEC.encode(buf, mob.entityType());
				ByteBufCodecs.COMPOUND_TAG.encode(buf, mob.entityTag());
				ByteBufCodecs.VAR_INT.encode(buf, mob.slot());
				ByteBufCodecs.VAR_INT.encode(buf, mob.width());
				ByteBufCodecs.VAR_INT.encode(buf, mob.height());
				ByteBufCodecs.VAR_INT.encode(buf, mob.cost());
				ByteBufCodecs.BOOL.encode(buf, mob.hostile());
				ByteBufCodecs.STRING_UTF8.encode(buf, mob.name());
				ByteBufCodecs.VAR_INT.encode(buf, mob.currentHealth());
				ByteBufCodecs.VAR_INT.encode(buf, mob.maxHealth());
			},
			buf -> new CapturedMob(
					UUIDUtil.STREAM_CODEC.decode(buf),
					ResourceLocation.STREAM_CODEC.decode(buf),
					ByteBufCodecs.COMPOUND_TAG.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.BOOL.decode(buf),
					ByteBufCodecs.STRING_UTF8.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf)));

	public static final StreamCodec<RegistryFriendlyByteBuf, List<CapturedMob>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

	public boolean isInsideSlot(int inventorySlot, int columns) {
		int offsetCol = inventorySlot % columns - slot % columns;
		int offsetRow = inventorySlot / columns - slot / columns;
		return offsetCol >= 0 && offsetCol < width && offsetRow >= 0 && offsetRow < height;
	}
}
