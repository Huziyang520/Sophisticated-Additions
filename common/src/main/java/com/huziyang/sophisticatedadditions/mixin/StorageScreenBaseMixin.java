package com.huziyang.sophisticatedadditions.mixin;

import com.huziyang.sophisticatedadditions.mobcatcher.CapturedMob;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherHelper;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherReleasePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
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
			int x = screen.getSlotX(slot);
			int y = screen.getSlotY(slot);
			if (x == StorageScreenBase.DISABLED_SLOT_X_POS) {
				continue;
			}
			int width = Math.max(16, mob.width() * 18 - 2);
			int height = Math.max(16, mob.height() * 18 - 2);
			graphics.fill(x, y, x + width, y + height, 0xFF2B2B2B);
			LivingEntity preview = level == null ? null : getPreviewEntity(mob, level);
			if (preview != null) {
				float entityHeight = Math.max(preview.getBbHeight(), 0.4F);
				float scale = 30.0F * (height / 70.0F) * (1.8F / entityHeight);
				scale = Math.max(4.0F, Math.min(scale, 80.0F));
				int screenX = screen.getLeftX() + x;
				int screenY = screen.getTopY() + y;
				EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, screenX, screenY, screenX + width, screenY + height, scale, 0.0625F, preview);
				continue;
			}
			ItemStack icon = getMobIcon(mob);
			if (!icon.isEmpty()) {
				graphics.item(icon, x + (width - 16) / 2, y + (height - 16) / 2);
			} else {
				String label = trimToWidth(font, mob.name(), Math.max(8, width - 2));
				graphics.text(font, label, x + Math.max(0, (width - font.width(label)) / 2), y + Math.max(0, (height - 8) / 2), 0xFFFFFF, true);
			}
		}
		clearPreviewCache(activeIds);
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
		Entity created = type.create(level, EntitySpawnReason.LOAD);
		if (!(created instanceof LivingEntity living)) {
			if (created != null) {
				created.discard();
			}
			return null;
		}
		try {
			living.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), mob.entityTag()));
		} catch (RuntimeException ignored) {
			living.discard();
			return null;
		}
		living.setId(nextPreviewId--);
		living.snapTo(0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
		PREVIEW_CACHE.put(mob.id(), new PreviewCache(tagHash, level, living));
		return living;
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
