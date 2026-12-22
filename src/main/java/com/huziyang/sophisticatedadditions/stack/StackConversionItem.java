package com.huziyang.sophisticatedadditions.stack;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.util.PlayerStorages;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.platform.RegistryRegistrationContext;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.stack.StackUpgradeItem;

import java.util.Map;
import java.util.function.Consumer;

public class StackConversionItem extends Item {
	private final int sourceTier;
	private final int targetTier;

	public StackConversionItem(int sourceTier, int targetTier) {
		super(RegistryRegistrationContext.itemProperties());
		this.sourceTier = sourceTier;
		this.targetTier = targetTier;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		ItemStack held = player.getItemInHand(hand);
		ItemStack target = StackTiers.stackFor(targetTier);
		if (target.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.sophisticatedadditions.target_missing"));
			return InteractionResult.SUCCESS_SERVER;
		}
		for (IStorageWrapper wrapper : PlayerStorages.wrappers(player)) {
			for (Map.Entry<Integer, IUpgradeWrapper> entry : wrapper.getUpgradeHandler().getSlotWrappers().entrySet()) {
				ItemStack installed = entry.getValue().getUpgradeStack();
				if (installed.getItem() instanceof StackUpgradeItem && StackTiers.tierOf(installed) == sourceTier) {
					wrapper.getUpgradeHandler().setStackInSlot(entry.getKey(), target.copy());
					wrapper.getUpgradeHandler().saveInventory();
					if (!player.isCreative()) {
						held.shrink(1);
					}
					player.sendOverlayMessage(Component.translatable("message.sophisticatedadditions.converted", target.getHoverName()));
					return InteractionResult.SUCCESS_SERVER;
				}
			}
		}
		player.sendOverlayMessage(Component.translatable("message.sophisticatedadditions.no_matching_upgrade"));
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("tooltip.sophisticatedadditions.stack_conversion", Component.translatable(StackTiers.tooltipKey(sourceTier)), Component.translatable(StackTiers.tooltipKey(targetTier))).withStyle(ChatFormatting.DARK_GRAY));
		tooltip.accept(Component.translatable("tooltip.sophisticatedadditions.stack_conversion_usage").withStyle(ChatFormatting.GRAY));
	}
}
