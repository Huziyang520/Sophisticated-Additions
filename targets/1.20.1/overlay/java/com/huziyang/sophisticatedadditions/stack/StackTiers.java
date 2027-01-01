package com.huziyang.sophisticatedadditions.stack;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class StackTiers {
	private static final ResourceLocation[] IDS = {
			ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "stack_upgrade_starter_tier"),
			ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "stack_upgrade_tier_1"),
			ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "stack_upgrade_tier_2"),
			ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "stack_upgrade_tier_3"),
			ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "stack_upgrade_tier_4")
	};
	public static final int MAX_TIER = 4;

	private StackTiers() {
	}

	public static int tierOf(ItemStack stack) {
		ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		for (int i = 0; i < IDS.length; i++) {
			if (IDS[i].equals(id)) {
				return i;
			}
		}
		return -1;
	}

	public static ItemStack stackFor(int tier) {
		if (tier < 0 || tier > MAX_TIER) {
			return ItemStack.EMPTY;
		}
		Item item = BuiltInRegistries.ITEM.getOptional(IDS[tier]).orElse(null);
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	public static ResourceLocation idFor(int tier) {
		return IDS[tier];
	}

	public static String tooltipKey(int tier) {
		return "tooltip.sophisticatedadditions.tier." + (tier == 0 ? "starter" : "tier_" + tier);
	}
}
