package com.huziyang.sophisticatedadditions.alchemy;

import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.mixin.ZombieVillagerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedcore.util.FilterItemStackHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AlchemyUpgradeWrapper extends UpgradeWrapperBase<AlchemyUpgradeWrapper, AlchemyUpgradeItem> implements ITickableUpgrade {
	private static final String TAG_FILTERS = "alchemy_filters";
	private static final String TAG_MATCH_ALL = "alchemy_match_all";
	private static final String TAG_MATCH_DURATION = "alchemy_match_duration";
	private static final String TAG_MATCH_AMPLIFIER = "alchemy_match_amplifier";
	private static final String TAG_ENTITY_MATCH = "alchemy_entity_match";

	private long nextScanTick;
	private boolean consuming;
	@Nullable
	private LivingEntity consumeTarget;
	private int consumeTicksLeft;
	private ItemStack consumeStack = ItemStack.EMPTY;
	@Nullable
	private AlchemyFilterHandler filterHandler;

	public AlchemyUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
		super(storageWrapper, upgrade, upgradeSaveHandler);
	}

	private List<AlchemyFilterEntry> readEntries() {
		List<AlchemyFilterEntry> stored = new ArrayList<>();
		CompoundTag tag = upgrade.getTag();
		if (tag != null && tag.contains(TAG_FILTERS, Tag.TAG_LIST)) {
			ListTag list = tag.getList(TAG_FILTERS, Tag.TAG_COMPOUND);
			for (int i = 0; i < list.size(); i++) {
				CompoundTag entry = list.getCompound(i);
				ItemStack filter = entry.contains("filter", Tag.TAG_COMPOUND) ? ItemStack.of(entry.getCompound("filter")) : ItemStack.EMPTY;
				AlchemyCondition condition = AlchemyCondition.fromName(entry.getString("condition"));
				float value = entry.getFloat("value");
				stored.add(new AlchemyFilterEntry(filter, condition, value));
			}
		}
		int needed = upgradeItem.getFilterSlotCount();
		while (stored.size() < needed) {
			stored.add(new AlchemyFilterEntry(ItemStack.EMPTY, AlchemyCondition.NEVER, -1.0F));
		}
		return stored;
	}

	private void storeEntries(List<AlchemyFilterEntry> entries) {
		CompoundTag tag = upgrade.getOrCreateTag();
		ListTag list = new ListTag();
		for (AlchemyFilterEntry entry : entries) {
			CompoundTag entryTag = new CompoundTag();
			if (!entry.filter().isEmpty()) {
				entryTag.put("filter", entry.filter().save(new CompoundTag()));
			}
			entryTag.putString("condition", entry.condition().getSerializedName());
			entryTag.putFloat("value", entry.value());
			list.add(entryTag);
		}
		tag.put(TAG_FILTERS, list);
		save();
	}

	public AlchemyCondition getCondition(int slot) {
		return readEntries().get(slot).condition();
	}

	public float getValue(int slot) {
		return readEntries().get(slot).value();
	}

	public void setConditionValue(int slot, AlchemyCondition condition, float value) {
		List<AlchemyFilterEntry> updated = new ArrayList<>(readEntries());
		updated.set(slot, updated.get(slot).withCondition(condition, value));
		storeEntries(updated);
	}

	public void setFilter(int slot, ItemStack filter) {
		List<AlchemyFilterEntry> updated = new ArrayList<>(readEntries());
		AlchemyFilterEntry current = updated.get(slot);
		AlchemyFilterEntry replacement;
		if (filter.isEmpty()) {
			replacement = new AlchemyFilterEntry(ItemStack.EMPTY, AlchemyCondition.NEVER, -1.0F);
		} else if (current.filter().isEmpty()) {
			AlchemyCondition condition = pickInitialCondition(filter);
			replacement = new AlchemyFilterEntry(filter.copyWithCount(1), condition, condition.defaultValue());
		} else {
			replacement = current.withFilter(filter.copyWithCount(1));
		}
		updated.set(slot, replacement);
		storeEntries(updated);
	}

	public boolean isValidAlchemyItem(ItemStack stack) {
		if (stack.isEmpty() || !isAlchemyItem(stack)) {
			return false;
		}
		for (AlchemyFilterEntry entry : readEntries()) {
			if (ItemStack.isSameItemSameTags(entry.filter(), stack)) {
				return false;
			}
		}
		return true;
	}

	public boolean hasNoFilter(int slot) {
		return readEntries().get(slot).filter().isEmpty();
	}

	public AlchemyFilterHandler getFilterHandler() {
		if (filterHandler == null) {
			filterHandler = new AlchemyFilterHandler(upgradeItem.getFilterSlotCount());
			List<AlchemyFilterEntry> entries = readEntries();
			for (int i = 0; i < entries.size(); i++) {
				filterHandler.setStackInSlot(i, entries.get(i).filter().copy());
			}
		}
		return filterHandler;
	}

	@Override
	public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
		if (level.isClientSide() || level.getGameTime() < nextScanTick) {
			return;
		}
		if (consuming) {
			continueConsumption(level);
			return;
		}
		if (entity instanceof LivingEntity living) {
			tryUseOn(living);
		} else {
			int scanRange = Config.ALCHEMY_SCAN_RANGE.get();
			for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(scanRange), this::isTargetAllowed)) {
				tryUseOn(candidate);
				if (consuming) {
					break;
				}
			}
		}
		if (!consuming) {
			nextScanTick = level.getGameTime() + Config.ALCHEMY_SCAN_INTERVAL_TICKS.get();
		}
	}

	private void continueConsumption(Level level) {
		consumeTicksLeft--;
		if (consumeTicksLeft > 0) {
			return;
		}
		LivingEntity target = consumeTarget;
		ItemStack item = consumeStack;
		consuming = false;
		consumeTarget = null;
		consumeStack = ItemStack.EMPTY;
		consumeTicksLeft = 0;
		if (target != null && !item.isEmpty()) {
			ItemStack remainder = applyConsumedItem(level, target, item);
			if (!remainder.isEmpty()) {
				ITrackedContentsItemHandler inventory = storageWrapper.getInventoryForUpgradeProcessing();
				ItemStack leftover = insertIntoInventory(inventory, remainder);
				if (!leftover.isEmpty()) {
					Block.popResource(level, target.blockPosition(), leftover);
				}
			}
		}
		nextScanTick = level.getGameTime() + Config.ALCHEMY_SCAN_INTERVAL_TICKS.get();
	}

	private ItemStack applyConsumedItem(Level level, LivingEntity target, ItemStack single) {
		if (single.is(Items.SPLASH_POTION)) {
			level.playSound(null, target.getX() + target.getBbWidth() / 2.0D, target.getY(), target.getZ() + target.getBbWidth() / 2.0D,
					SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
			for (MobEffectInstance instance : PotionUtils.getMobEffects(single)) {
				if (instance.getEffect().isInstantenous()) {
					instance.getEffect().applyInstantenousEffect(null, null, target, instance.getAmplifier(), 1.0D);
				} else {
					target.addEffect(new MobEffectInstance(instance));
				}
			}
			return ItemStack.EMPTY;
		}
		if (single.is(Items.GOLDEN_APPLE) && target instanceof ZombieVillager villager && villager.hasEffect(MobEffects.WEAKNESS)) {
			((ZombieVillagerAccessor) villager).sophisticatedAdditions$startConverting(null, level.getRandom().nextInt(2401) + 3600);
			return ItemStack.EMPTY;
		}
		ItemStack remainder = single.finishUsingItem(level, target);
		if (single.is(Items.POTION) && !(target instanceof Player)) {
			return new ItemStack(Items.GLASS_BOTTLE);
		}
		return remainder;
	}

	private void tryUseOn(LivingEntity target) {
		int maxSlots = storageWrapper.getInventoryForUpgradeProcessing().getSlotCount();
		ITrackedContentsItemHandler inventory = storageWrapper.getInventoryForUpgradeProcessing();
		for (AlchemyFilterEntry entry : readEntries()) {
			if (entry.filter().isEmpty() || !entry.condition().test(target, entry.value()) || !canUseFor(target, entry.filter())) {
				continue;
			}
			for (int slot = 0; slot < maxSlots; slot++) {
				ItemStack candidate = inventory.getStackInSlot(slot);
				if (candidate.isEmpty() || !isAlchemyItem(candidate) || !matchesFilter(candidate, entry.filter())) {
					continue;
				}
				int useTicks = candidate.getUseDuration();
				consumeTicksLeft = Math.max(1, useTicks > 0 ? useTicks : 32);
				consuming = true;
				consumeTarget = target;
				consumeStack = candidate.copyWithCount(1);
				candidate.shrink(1);
				inventory.setStackInSlot(slot, candidate.isEmpty() ? ItemStack.EMPTY : candidate);
				return;
			}
		}
	}

	private boolean isTargetAllowed(LivingEntity entity) {
		if (!entity.isAlive()) {
			return false;
		}
		return switch (getEntityMatch()) {
			case PLAYERS -> entity instanceof Player;
			case ENTITIES -> !(entity instanceof Player);
			case PLAYERS_AND_ENTITIES -> true;
		};
	}

	private boolean canUseFor(LivingEntity target, ItemStack filter) {
		List<MobEffectInstance> potion = PotionUtils.getMobEffects(filter);
		if (!potion.isEmpty() && !filter.is(Items.GOLDEN_APPLE)) {
			return potionNeedsEffect(target, potion);
		}
		if (filter.is(Items.GOLDEN_APPLE)) {
			if (target instanceof ZombieVillager villager) {
				return !villager.isConverting() && villager.hasEffect(MobEffects.WEAKNESS);
			}
			return target instanceof Player && consumableWouldHelp(target, filter);
		}
		if (filter.is(Items.MILK_BUCKET)) {
			return !target.getActiveEffects().isEmpty();
		}
		if (filter.is(Items.HONEY_BOTTLE)) {
			return target.hasEffect(MobEffects.POISON);
		}
		return target instanceof Player && consumableWouldHelp(target, filter);
	}

	private boolean potionNeedsEffect(LivingEntity target, List<MobEffectInstance> effects) {
		boolean requireAnyMissing = shouldMatchAllEffects();
		for (MobEffectInstance instance : effects) {
			boolean active = targetHasEffect(target, instance.getEffect(), instance.getAmplifier());
			if (requireAnyMissing ? !active : active) {
				return requireAnyMissing;
			}
		}
		return !requireAnyMissing;
	}

	private boolean consumableWouldHelp(LivingEntity target, ItemStack filter) {
		FoodProperties food = filter.getItem().getFoodProperties();
		if (food == null) {
			return false;
		}
		boolean requireAnyMissing = shouldMatchAllEffects();
		for (var possible : food.getEffects()) {
			return statusEffectsMissing(target, List.of(possible.getFirst()), requireAnyMissing);
		}
		return false;
	}

	private boolean targetHasEffect(LivingEntity target, MobEffect effect, int amplifier) {
		MobEffectInstance active = target.getEffect(effect);
		if (active == null) {
			return false;
		}
		return !shouldMatchEffectAmplifier() || active.getAmplifier() >= amplifier;
	}

	private boolean statusEffectsMissing(LivingEntity target, List<MobEffectInstance> effects, boolean requireAnyMissing) {
		for (MobEffectInstance instance : effects) {
			boolean present = targetHasEffect(target, instance.getEffect(), instance.getAmplifier());
			if (requireAnyMissing && !present) {
				return true;
			}
			if (!requireAnyMissing && present) {
				return false;
			}
		}
		return !requireAnyMissing;
	}

	private boolean matchesFilter(ItemStack stack, ItemStack filter) {
		if (shouldMatchAllEffects() && shouldMatchEffectDuration() && shouldMatchEffectAmplifier()) {
			return ItemStack.isSameItemSameTags(filter, stack);
		}
		List<MobEffectInstance> stackPotions = PotionUtils.getMobEffects(stack);
		List<MobEffectInstance> filterPotions = PotionUtils.getMobEffects(filter);
		if (stackPotions.isEmpty() || filterPotions.isEmpty()) {
			return ItemStack.isSameItemSameTags(filter, stack);
		}
		for (MobEffectInstance wanted : filterPotions) {
			if (!containsMatchingEffect(stackPotions, wanted)) {
				return false;
			}
			if (!shouldMatchAllEffects()) {
				return true;
			}
		}
		return true;
	}

	private boolean containsMatchingEffect(List<MobEffectInstance> contents, MobEffectInstance wanted) {
		for (MobEffectInstance candidate : contents) {
			if (candidate.getEffect() != wanted.getEffect()) {
				continue;
			}
			if (shouldMatchEffectAmplifier() && candidate.getAmplifier() != wanted.getAmplifier()) {
				continue;
			}
			if (shouldMatchEffectDuration() && candidate.getDuration() != wanted.getDuration()) {
				continue;
			}
			return true;
		}
		return false;
	}

	private static boolean isAlchemyItem(ItemStack stack) {
		if (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION)
				|| stack.is(Items.GOLDEN_APPLE) || stack.is(Items.MILK_BUCKET) || stack.is(Items.HONEY_BOTTLE)) {
			return true;
		}
		FoodProperties food = stack.getItem().getFoodProperties();
		return food != null && !food.getEffects().isEmpty();
	}

	private AlchemyCondition pickInitialCondition(ItemStack filter) {
		if (filter.is(Items.MILK_BUCKET) || filter.is(Items.HONEY_BOTTLE)) {
			return AlchemyCondition.NEGATIVE_EFFECT;
		}
		List<MobEffectInstance> potion = PotionUtils.getMobEffects(filter);
		if (!potion.isEmpty() && !filter.is(Items.GOLDEN_APPLE)) {
			return conditionForEffect(potion.get(0).getEffect());
		}
		FoodProperties food = filter.getItem().getFoodProperties();
		if (food != null && !food.getEffects().isEmpty()) {
			return conditionForEffect(food.getEffects().get(0).getFirst().getEffect());
		}
		return AlchemyCondition.NEVER;
	}

	private static ItemStack insertIntoInventory(ITrackedContentsItemHandler inventory, ItemStack stack) {
		ItemStack remaining = stack.copy();
		for (int slot = 0; slot < inventory.getSlotCount() && !remaining.isEmpty(); slot++) {
			ItemStack existing = inventory.getStackInSlot(slot);
			int limit = Math.min(inventory.getSlotLimit(slot), existing.isEmpty() ? remaining.getMaxStackSize() : existing.getMaxStackSize());
			if (!existing.isEmpty() && ItemStack.isSameItemSameTags(existing, remaining) && existing.getCount() < limit) {
				int moved = Math.min(remaining.getCount(), limit - existing.getCount());
				existing.grow(moved);
				remaining.shrink(moved);
				inventory.setStackInSlot(slot, existing);
			}
		}
		for (int slot = 0; slot < inventory.getSlotCount() && !remaining.isEmpty(); slot++) {
			if (inventory.getStackInSlot(slot).isEmpty()) {
				int limit = Math.min(inventory.getSlotLimit(slot), remaining.getMaxStackSize());
				int moved = Math.min(remaining.getCount(), limit);
				inventory.setStackInSlot(slot, remaining.copyWithCount(moved));
				remaining.shrink(moved);
			}
		}
		return remaining;
	}

	private static final java.util.Map<MobEffect, AlchemyCondition> EFFECT_CONDITIONS = java.util.Map.of(
			MobEffects.WATER_BREATHING, AlchemyCondition.UNDER_WATER,
			MobEffects.HEAL, AlchemyCondition.HURT,
			MobEffects.REGENERATION, AlchemyCondition.HURT,
			MobEffects.FIRE_RESISTANCE, AlchemyCondition.ON_FIRE,
			MobEffects.MOVEMENT_SPEED, AlchemyCondition.SPRINTING,
			MobEffects.DIG_SPEED, AlchemyCondition.MINING,
			MobEffects.SLOW_FALLING, AlchemyCondition.FALLING);

	private static AlchemyCondition conditionForEffect(MobEffect effect) {
		return EFFECT_CONDITIONS.getOrDefault(effect, AlchemyCondition.ALWAYS);
	}

	public boolean shouldMatchAllEffects() {
		CompoundTag tag = upgrade.getTag();
		return tag == null || !tag.contains(TAG_MATCH_ALL) || tag.getBoolean(TAG_MATCH_ALL);
	}

	public void setMatchAllEffects(boolean value) {
		upgrade.getOrCreateTag().putBoolean(TAG_MATCH_ALL, value);
		save();
	}

	public boolean shouldMatchEffectDuration() {
		CompoundTag tag = upgrade.getTag();
		return tag == null || !tag.contains(TAG_MATCH_DURATION) || tag.getBoolean(TAG_MATCH_DURATION);
	}

	public void setMatchEffectDuration(boolean value) {
		upgrade.getOrCreateTag().putBoolean(TAG_MATCH_DURATION, value);
		save();
	}

	public boolean shouldMatchEffectAmplifier() {
		CompoundTag tag = upgrade.getTag();
		return tag == null || !tag.contains(TAG_MATCH_AMPLIFIER) || tag.getBoolean(TAG_MATCH_AMPLIFIER);
	}

	public void setMatchEffectAmplifier(boolean value) {
		upgrade.getOrCreateTag().putBoolean(TAG_MATCH_AMPLIFIER, value);
		save();
	}

	public AlchemyEntityMatch getEntityMatch() {
		CompoundTag tag = upgrade.getTag();
		return AlchemyEntityMatch.fromName(tag == null ? AlchemyEntityMatch.PLAYERS_AND_ENTITIES.name() : tag.getString(TAG_ENTITY_MATCH));
	}

	public void setEntityMatch(AlchemyEntityMatch entityMatch) {
		upgrade.getOrCreateTag().putString(TAG_ENTITY_MATCH, entityMatch.name());
		save();
	}

	public class AlchemyFilterHandler extends FilterItemStackHandler {
		public AlchemyFilterHandler(int size) {
			super(size);
		}

		@Override
		protected void onContentsChanged(int slot) {
			super.onContentsChanged(slot);
			setFilter(slot, getStackInSlot(slot));
			save();
		}

		@Override
		public boolean isItemValid(int slot, net.fabricmc.fabric.api.transfer.v1.item.ItemVariant resource) {
			ItemStack stack = resource.toStack(1);
			return stack.isEmpty() || isValidAlchemyItem(stack);
		}
	}
}
