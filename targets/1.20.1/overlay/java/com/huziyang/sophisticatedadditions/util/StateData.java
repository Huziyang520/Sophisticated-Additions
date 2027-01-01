package com.huziyang.sophisticatedadditions.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class StateData {
	private StateData() {
	}

	public static CompoundTag read(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		return tag == null ? new CompoundTag() : tag.copy();
	}

	public static void write(ItemStack stack, CompoundTag tag) {
		stack.setTag(tag);
	}

	public static boolean getBoolean(ItemStack stack, String key, boolean fallback) {
		CompoundTag tag = read(stack);
		return tag.contains(key) ? tag.getBoolean(key) : fallback;
	}

	public static void setBoolean(ItemStack stack, String key, boolean value) {
		CompoundTag tag = read(stack);
		tag.putBoolean(key, value);
		write(stack, tag);
	}
}
