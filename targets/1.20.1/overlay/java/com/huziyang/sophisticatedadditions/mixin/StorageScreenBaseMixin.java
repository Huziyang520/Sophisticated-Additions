package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.mobcatcher.CapturedMob;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherHelper;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherReleasePayload;
import net.minecraft.network.FriendlyByteBuf;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Mixin(StorageScreenBase.class)
public abstract class StorageScreenBaseMixin {
	private static final Map<UUID, PreviewCache> PREVIEW_CACHE = new HashMap<>();
	private static int nextPreviewId = -100000;

	private record PreviewCache(int tagHash, Level level, LivingEntity entity) {
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void sophisticatedAdditions$releaseCapturedMob(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (button != 0) {
			return;
		}
		StorageScreenBase<?> screen = (StorageScreenBase<?>) (Object) this;
		StorageContainerMenuBase<?> menu = screen.getMenu();
		Slot slot = screen.findSlot(mouseX, mouseY);
		if (slot == null || !menu.isStorageInventorySlot(slot.index)) {
			return;
		}
		CapturedMob mob = MobCatcherHelper.getMobAtSlot(menu.getStorageWrapper(), slot.index);
		if (mob == null) {
			return;
		}
		FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
		buf.writeUUID(mob.id());
		ClientPlayNetworking.send(MobCatcherReleasePayload.CHANNEL, buf);
		cir.setReturnValue(true);
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void sophisticatedAdditions$renderCapturedMobs(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		StorageScreenBase<?> screen = (StorageScreenBase<?>) (Object) this;
		StorageContainerMenuBase<?> menu = screen.getMenu();
		List<CapturedMob> mobs = MobCatcherHelper.getCapturedMobs(menu.getStorageWrapper());
		if (mobs.isEmpty()) {
			clearPreviewCache(Set.of());
			return;
		}
		Font font = Minecraft.getInstance().font;
		Level level = Minecraft.getInstance().level;
		Set<UUID> activeIds = new HashSet<>();
		for (CapturedMob mob : mobs) {
			activeIds.add(mob.id());
			if (mob.slot() < 0 || mob.slot() >= menu.getNumberOfStorageInventorySlots()) {
				continue;
			}
			Slot slot = menu.getSlot(mob.slot());
			int x = slot.x;
			int y = slot.y;
			if (x == StorageScreenBase.DISABLED_SLOT_X_POS) {
				continue;
			}
			int width = Math.max(16, mob.width() * 18 - 2);
			int height = Math.max(16, mob.height() * 18 - 2);
			int screenX = screen.getLeftX() + x;
			int screenY = screen.getTopY() + y;
			graphics.fill(screenX, screenY, screenX + width, screenY + height, 0xFF2B2B2B);
			LivingEntity preview = level == null ? null : getPreviewEntity(mob, level);
			if (preview != null) {
				float entityHeight = Math.max(preview.getBbHeight(), 0.4F);
				float scale = 30.0F * (height / 70.0F) * (1.8F / entityHeight);
				scale = Math.max(4.0F, Math.min(scale, 80.0F));
				int centerX = screenX + width / 2;
				double renderedHeight = scale * entityHeight;
				int feetY = (int) Math.round(screenY + (height + renderedHeight) * 0.5D);
				int bodyCenterY = (int) Math.round(feetY - renderedHeight * 0.5D);
				InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, centerX, feetY, (int) scale, centerX - mouseX, bodyCenterY - mouseY, preview);
				continue;
			}
			ItemStack icon = getMobIcon(mob);
			if (!icon.isEmpty()) {
				graphics.renderItem(icon, screenX + (width - 16) / 2, screenY + (height - 16) / 2);
			} else {
				String label = trimToWidth(font, mob.name(), Math.max(8, width - 2));
				graphics.drawString(font, label, screenX + Math.max(0, (width - font.width(label)) / 2), screenY + Math.max(0, (height - 8) / 2), 0xFFFFFF, true);
			}
		}
		clearPreviewCache(activeIds);
		for (CapturedMob mob : mobs) {
			if (mob.slot() < 0 || mob.slot() >= menu.getNumberOfStorageInventorySlots()) {
				continue;
			}
			Slot slot = menu.getSlot(mob.slot());
			int x = screen.getLeftX() + slot.x;
			int y = screen.getTopY() + slot.y;
			int width = Math.max(16, mob.width() * 18 - 2);
			int height = Math.max(16, mob.height() * 18 - 2);
			if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height) {
				List<Component> lines = List.of(Component.literal(mob.name()),
						Component.translatable("gui.sophisticatedadditions.status.mob_catcher_release_hint"));
				graphics.renderTooltip(Minecraft.getInstance().font, lines, Optional.empty(), mouseX, mouseY);
				break;
			}
		}
	}

	private static void clearPreviewCache(Set<UUID> activeIds) {
		PREVIEW_CACHE.entrySet().removeIf(entry -> {
			if (activeIds.contains(entry.getKey())) {
				return false;
			}
			entry.getValue().entity().discard();
			return true;
		});
	}

	private static LivingEntity getPreviewEntity(CapturedMob mob, Level level) {
		int tagHash = mob.entityTag().hashCode();
		PreviewCache cached = PREVIEW_CACHE.get(mob.id());
		if (cached != null && cached.level() == level && cached.tagHash() == tagHash) {
			return cached.entity();
		}
		if (cached != null) {
			cached.entity().discard();
			PREVIEW_CACHE.remove(mob.id());
		}
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(mob.entityType()).orElse(null);
		if (type == null) {
			return null;
		}
		Entity created = type.create(level);
		if (!(created instanceof LivingEntity living)) {
			if (created != null) {
				created.discard();
			}
			return null;
		}
		try {
			living.load(mob.entityTag());
		} catch (RuntimeException ignored) {
			living.discard();
			return null;
		}
		living.setId(nextPreviewId--);
		living.moveTo(0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
		PREVIEW_CACHE.put(mob.id(), new PreviewCache(tagHash, level, living));
		return living;
	}

	private static ItemStack getMobIcon(CapturedMob mob) {
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(mob.entityType()).orElse(null);
		if (type == null) {
			return ItemStack.EMPTY;
		}
		SpawnEggItem egg = SpawnEggItem.byId(type);
		return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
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
