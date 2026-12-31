package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.stack.StackConversionItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StorageContainerMenuBase.class)
public abstract class StorageContainerMenuBaseMixin {
	@Shadow
	public abstract int getTotalSlotsNumber();

	@Shadow
	protected abstract boolean isUpgradeSlot(int slot);

	@Shadow
	public abstract ItemStack getCarried();

	@Shadow
	public abstract void setCarried(ItemStack stack);

	@Shadow
	public abstract Slot getSlot(int slotId);

	@Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
	private void sophisticatedAdditions$handleConversion(int slotId, int dragType, ContainerInput clickType, Player player, CallbackInfo ci) {
		if (clickType != ContainerInput.PICKUP || dragType != 1 || slotId < 0 || slotId >= getTotalSlotsNumber() || !isUpgradeSlot(slotId)) {
			return;
		}
		ItemStack carried = getCarried();
		if (!(carried.getItem() instanceof StackConversionItem conversion)) {
			return;
		}
		Slot slot = getSlot(slotId);
		ItemStack slotStack = slot.getItem();
		if (conversion.canConvert(slotStack)) {
			ItemStack target = conversion.getTargetUpgradeStack();
			if (!target.isEmpty() && slot.mayPlace(target)) {
				slot.set(target.copy());
				slot.setChanged();
				if (!player.isCreative()) {
					carried.shrink(1);
					if (carried.isEmpty()) {
						setCarried(ItemStack.EMPTY);
					}
				}
				if (!player.level().isClientSide()) {
					player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SMITHING_TABLE_USE,
							SoundSource.PLAYERS, 0.8F, 1.0F);
				}
			}
		}
		ci.cancel();
	}
}
