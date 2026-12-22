package com.huziyang.sophisticatedadditions.stack;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.p3pp3rf1y.sophisticatedcore.platform.RegistryRegistrationContext;

import java.util.function.Consumer;

public class StackConversionItem extends Item {
	private final int sourceTier;
	private final int targetTier;

	public StackConversionItem(int sourceTier, int targetTier) {
		super(RegistryRegistrationContext.itemProperties());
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
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("tooltip.sophisticatedadditions.stack_conversion", Component.translatable(StackTiers.tooltipKey(sourceTier)), Component.translatable(StackTiers.tooltipKey(targetTier))).withStyle(ChatFormatting.DARK_GRAY));
		tooltip.accept(Component.translatable("tooltip.sophisticatedadditions.stack_conversion_usage").withStyle(ChatFormatting.GRAY));
	}
}
