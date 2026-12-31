package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.mobcatcher.CapturedMob;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherHelper;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherReleasePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(StorageScreenBase.class)
public abstract class StorageScreenBaseMixin {
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void sophisticatedAdditions$releaseCapturedMob(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!event.isLeftMouse()) {
			return;
		}
		StorageScreenBase<?> screen = (StorageScreenBase<?>) (Object) this;
		StorageContainerMenuBase<?> menu = screen.getMenu();
		Slot slot = screen.sophisticatedCore_findSlot(event.x(), event.y());
		if (slot == null || !menu.isStorageInventorySlot(slot.index)) {
			return;
		}
		CapturedMob mob = MobCatcherHelper.getMobAtSlot(menu.getStorageWrapper(), slot.index);
		if (mob == null) {
			return;
		}
		ClientPlayNetworking.send(new MobCatcherReleasePayload(mob.id()));
		cir.setReturnValue(true);
	}

	@Inject(method = "extractLabels", at = @At("TAIL"))
	private void sophisticatedAdditions$renderCapturedMobs(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		StorageScreenBase<?> screen = (StorageScreenBase<?>) (Object) this;
		StorageContainerMenuBase<?> menu = screen.getMenu();
		List<CapturedMob> mobs = MobCatcherHelper.getCapturedMobs(menu.getStorageWrapper());
		if (mobs.isEmpty()) {
			return;
		}
		Font font = Minecraft.getInstance().font;
		for (CapturedMob mob : mobs) {
			if (mob.slot() < 0 || mob.slot() >= menu.getNumberOfStorageInventorySlots()) {
				continue;
			}
			Slot slot = menu.getSlot(mob.slot());
			int x = screen.getSlotX(slot);
			int y = screen.getSlotY(slot);
			if (x == StorageScreenBase.DISABLED_SLOT_X_POS) {
				continue;
			}
			int width = Math.max(16, mob.width() * 18 - 2);
			int height = Math.max(16, mob.height() * 18 - 2);
			graphics.fill(x, y, x + width, y + height, 0xB02B2B2B);
			ItemStack icon = getMobIcon(mob);
			if (!icon.isEmpty()) {
				graphics.item(icon, x + (width - 16) / 2, y + (height - 16) / 2);
			} else {
				String label = trimToWidth(font, mob.name(), Math.max(8, width - 2));
				graphics.text(font, label, x + Math.max(0, (width - font.width(label)) / 2), y + Math.max(0, (height - 8) / 2), 0xFFFFFF, true);
			}
		}
	}

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void sophisticatedAdditions$renderCapturedMobTooltip(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		StorageScreenBase<?> screen = (StorageScreenBase<?>) (Object) this;
		StorageContainerMenuBase<?> menu = screen.getMenu();
		List<CapturedMob> mobs = MobCatcherHelper.getCapturedMobs(menu.getStorageWrapper());
		if (mobs.isEmpty()) {
			return;
		}
		double mouseX = GuiHelper.getMouseX();
		double mouseY = GuiHelper.getMouseY();
		for (CapturedMob mob : mobs) {
			if (mob.slot() < 0 || mob.slot() >= menu.getNumberOfStorageInventorySlots()) {
				continue;
			}
			Slot slot = menu.getSlot(mob.slot());
			int x = screen.getLeftX() + screen.getSlotX(slot);
			int y = screen.getTopY() + screen.getSlotY(slot);
			int width = Math.max(16, mob.width() * 18 - 2);
			int height = Math.max(16, mob.height() * 18 - 2);
			if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height) {
				List<Component> lines = List.of(Component.literal(mob.name()),
						Component.translatable("gui.sophisticatedadditions.status.mob_catcher_release_hint"));
				graphics.setTooltipForNextFrame(Minecraft.getInstance().font, lines, Optional.empty(), (int) mouseX, (int) mouseY);
				break;
			}
		}
	}

	private static ItemStack getMobIcon(CapturedMob mob) {
		return BuiltInRegistries.ENTITY_TYPE.getOptional(mob.entityType())
				.flatMap(SpawnEggItem::byId)
				.map(holder -> new ItemStack(holder.value()))
				.orElse(ItemStack.EMPTY);
	}

	private static String trimToWidth(Font font, String text, int maxWidth) {
		if (font.width(text) <= maxWidth) {
			return text;
		}
		String result = text;
		while (result.length() > 1 && font.width(result) > maxWidth) {
			result = result.substring(0, result.length() - 1);
		}
		return result;
	}
}
