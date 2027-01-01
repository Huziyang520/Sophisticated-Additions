package com.huziyang.sophisticatedadditions.stack;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class StackConversionItem extends Item {
	private final int sourceTier;
	private final int targetTier;

	public StackConversionItem(int sourceTier, int targetTier) {
		super(new Item.Properties());
		this.sourceTier = sourceTier;
		this.targetTier = targetTier;
	}

	public boolean canConvert(ItemStack upgradeStack) {
		return StackTiers.tierOf(upgradeStack) == sourceTier;
	}

	public ItemStack getTargetUpgradeStack() {
		return StackTiers.stackFor(targetTier);
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("tooltip.sophisticatedadditions.stack_conversion", Component.translatable(StackTiers.tooltipKey(sourceTier)), Component.translatable(StackTiers.tooltipKey(targetTier))).withStyle(ChatFormatting.DARK_GRAY));
		tooltip.add(Component.translatable("tooltip.sophisticatedadditions.stack_conversion_usage").withStyle(ChatFormatting.GRAY));
	}
}
