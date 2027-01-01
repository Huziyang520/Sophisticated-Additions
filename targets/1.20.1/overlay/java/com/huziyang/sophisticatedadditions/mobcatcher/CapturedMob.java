package com.huziyang.sophisticatedadditions.mobcatcher;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record CapturedMob(UUID id, ResourceLocation entityType, CompoundTag entityTag, int slot, int width, int height, int cost,
		boolean hostile, String name, int currentHealth, int maxHealth) {
	public CompoundTag toTag() {
		CompoundTag tag = new CompoundTag();
		tag.putUUID("id", id);
		tag.putString("entity_type", entityType.toString());
		tag.put("entity_tag", entityTag);
		tag.putInt("slot", slot);
		tag.putInt("width", width);
		tag.putInt("height", height);
		tag.putInt("cost", cost);
		tag.putBoolean("hostile", hostile);
		tag.putString("name", name);
		tag.putInt("current_health", currentHealth);
		tag.putInt("max_health", maxHealth);
		return tag;
	}

	public static CapturedMob fromTag(CompoundTag tag) {
		return new CapturedMob(tag.getUUID("id"), ResourceLocation.parse(tag.getString("entity_type")),
				tag.getCompound("entity_tag"), tag.getInt("slot"), tag.getInt("width"), tag.getInt("height"),
				tag.getInt("cost"), tag.getBoolean("hostile"), tag.getString("name"),
				tag.getInt("current_health"), tag.getInt("max_health"));
	}

	public boolean isInsideSlot(int inventorySlot, int columns) {
		int offsetCol = inventorySlot % columns - slot % columns;
		int offsetRow = inventorySlot / columns - slot / columns;
		return offsetCol >= 0 && offsetCol < width && offsetRow >= 0 && offsetRow < height;
	}
}
