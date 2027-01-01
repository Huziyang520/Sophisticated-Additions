package com.huziyang.sophisticatedadditions.util;

import com.huziyang.sophisticatedadditions.init.ModDataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class StateData {
	private StateData() {
	}

	public static CompoundTag read(ItemStack stack) {
		CustomData data = stack.get(ModDataComponents.STATE.get());
		return data == null ? new CompoundTag() : data.copyTag();
	}

	public static void write(ItemStack stack, CompoundTag tag) {
		stack.set(ModDataComponents.STATE.get(), CustomData.of(tag));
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
