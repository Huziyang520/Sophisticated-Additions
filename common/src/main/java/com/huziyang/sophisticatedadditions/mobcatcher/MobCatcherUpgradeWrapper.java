package com.huziyang.sophisticatedadditions.mobcatcher;

import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.init.ModDataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class MobCatcherUpgradeWrapper extends UpgradeWrapperBase<MobCatcherUpgradeWrapper, MobCatcherUpgradeItem> {
	public MobCatcherUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
		super(storageWrapper, upgrade, upgradeSaveHandler);
	}

	@Override
	public boolean hideSettingsTab() {
		return true;
	}

	@Override
	public boolean canBeDisabled() {
		return false;
	}

	public boolean isAdvanced() {
		return upgradeItem.isAdvanced();
	}

	public int getMaxSlotCost() {
		return isAdvanced() ? Config.MOB_CATCHER_ADVANCED_MAX_SLOT_COST.getAsInt() : Config.MOB_CATCHER_BASIC_MAX_SLOT_COST.getAsInt();
	}

	public List<CapturedMob> getCapturedMobs() {
		return upgrade.getOrDefault(ModDataComponents.MOB_CATCHER_CAPTURED.get(), List.of());
	}

	private void writeCapturedMobs(List<CapturedMob> mobs) {
		if (mobs.isEmpty()) {
			upgrade.remove(ModDataComponents.MOB_CATCHER_CAPTURED.get());
		} else {
			upgrade.set(ModDataComponents.MOB_CATCHER_CAPTURED.get(), List.copyOf(mobs));
		}
		save();
	}

	public void addCaptured(CapturedMob mob) {
		List<CapturedMob> mobs = new ArrayList<>(getCapturedMobs());
		mobs.add(mob);
		writeCapturedMobs(mobs);
	}

	public boolean removeCaptured(UUID id) {
		List<CapturedMob> mobs = new ArrayList<>(getCapturedMobs());
		boolean removed = mobs.removeIf(mob -> mob.id().equals(id));
		if (removed) {
			writeCapturedMobs(mobs);
		}
		return removed;
	}

	public boolean isInsideSlot(int slot) {
		int columns = getColumns(storageWrapper);
		for (CapturedMob mob : getCapturedMobs()) {
			if (mob.isInsideSlot(slot, columns)) {
				return true;
			}
		}
		return false;
	}

	public Set<Integer> getOccupiedSlots() {
		int columns = getColumns(storageWrapper);
		int total = storageWrapper.getInventoryHandler().getSlotCount();
		Set<Integer> slots = new HashSet<>();
		for (CapturedMob mob : getCapturedMobs()) {
			for (int dy = 0; dy < mob.height(); dy++) {
				for (int dx = 0; dx < mob.width(); dx++) {
					int occupied = mob.slot() + dy * columns + dx;
					if (occupied >= 0 && occupied < total) {
						slots.add(occupied);
					}
				}
			}
		}
		return slots;
	}

	public static int getColumns(IStorageWrapper storageWrapper) {
		int rows = Math.max(1, storageWrapper.getNumberOfSlotRows());
		int columnsTaken = storageWrapper.getColumnsTaken();
		int slots = storageWrapper.getInventoryHandler().getSlotCount();
		int fullWidthSlots = slots + rows * columnsTaken;
		int backgroundColumns = fullWidthSlots <= 81 ? 9 : 12;
		return Math.max(1, backgroundColumns - columnsTaken);
	}

	public int findFreeSlot(int width, int height) {
		int columns = getColumns(storageWrapper);
		InventoryHandler inventory = storageWrapper.getInventoryHandler();
		int total = inventory.getSlotCount();
		int rows = (int) Math.ceil((double) total / columns);
		if (width <= 0 || height <= 0 || width > columns || height > rows) {
			return -1;
		}
		List<CapturedMob> mobs = getCapturedMobs();
		for (int row = 0; row <= rows - height; row++) {
			for (int col = 0; col <= columns - width; col++) {
				int start = row * columns + col;
				if (isRectangleFree(start, width, height, columns, total, inventory, mobs)) {
					return start;
				}
			}
		}
		return -1;
	}

	private static boolean isRectangleFree(int start, int width, int height, int columns, int total, InventoryHandler inventory, List<CapturedMob> mobs) {
		for (int dy = 0; dy < height; dy++) {
			for (int dx = 0; dx < width; dx++) {
				int slot = start + dy * columns + dx;
				if (slot >= total || !inventory.getStackInSlot(slot).isEmpty()) {
					return false;
				}
				for (CapturedMob mob : mobs) {
					if (mob.isInsideSlot(slot, columns)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	public static int getSlotCost(LivingEntity entity, boolean hostile) {
		double width = Math.max(0.25D, entity.getBbWidth());
		double height = Math.max(0.25D, entity.getBbHeight());
		double maxHealth = Math.max(1.0D, Math.max(entity.getMaxHealth(), entity.getHealth()));
		double rawCost = 1.0D + width * height * Config.MOB_CATCHER_SIZE_COST_FACTOR.getAsDouble()
				+ maxHealth / Config.MOB_CATCHER_HEALTH_COST_DIVISOR.getAsDouble();
		if (hostile) {
			rawCost *= Config.MOB_CATCHER_HOSTILE_COST_MULTIPLIER.getAsDouble();
		}
		return Math.max(1, (int) Math.ceil(rawCost));
	}

	public static int[] getFootprint(LivingEntity entity, int slotCost) {
		int maxColumns = 12;
		int maxRows = 10;
		int maxWidth = Math.max(1, Math.min(maxColumns, slotCost));
		double targetAspect = Math.max(0.5D, Math.min(2.0D, entity.getBbWidth() / Math.max(0.25D, entity.getBbHeight())));
		int bestWidth = 1;
		int bestHeight = Math.max(1, Math.min(maxRows, slotCost));
		double bestError = Double.MAX_VALUE;
		int bestArea = Integer.MAX_VALUE;
		for (int width = 1; width <= maxWidth; width++) {
			int height = (slotCost + width - 1) / width;
			if (height > maxRows) {
				continue;
			}
			double aspectError = Math.abs(Math.log(((double) width / height) / targetAspect));
			int area = width * height;
			if (aspectError < bestError - 1.0E-6D || (Math.abs(aspectError - bestError) <= 1.0E-6D && area < bestArea)) {
				bestError = aspectError;
				bestArea = area;
				bestWidth = width;
				bestHeight = height;
			}
		}
		return new int[]{bestWidth, bestHeight};
	}

	public static CompoundTag saveEntity(LivingEntity entity, ServerLevel level) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
		entity.saveWithoutId(output);
		return output.buildResult();
	}

	public static boolean release(ServerLevel level, Player player, CapturedMob mob, Vec3 position) {
		EntityType<?> type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(mob.entityType()).orElse(null);
		if (type == null) {
			return false;
		}
		Entity entity = type.create(level, EntitySpawnReason.LOAD);
		if (!(entity instanceof LivingEntity living)) {
			if (entity != null) {
				entity.discard();
			}
			return false;
		}
		living.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), mob.entityTag()));
		living.snapTo(position.x, position.y, position.z, player.getYRot(), 0.0F);
		living.setDeltaMovement(Vec3.ZERO);
		if (!level.noCollision(living)) {
			living.discard();
			return false;
		}
		return level.addFreshEntity(living);
	}
}
