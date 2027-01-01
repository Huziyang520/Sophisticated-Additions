package com.huziyang.sophisticatedadditions.alchemy;

import net.minecraft.world.item.ItemStack;


public record AlchemyFilterEntry(ItemStack filter, AlchemyCondition condition, float value) {
	public AlchemyFilterEntry withFilter(ItemStack filter) {
		return new AlchemyFilterEntry(filter, condition, value);
	}

	public AlchemyFilterEntry withCondition(AlchemyCondition condition, float value) {
		return new AlchemyFilterEntry(filter, condition, value);
	}
}
