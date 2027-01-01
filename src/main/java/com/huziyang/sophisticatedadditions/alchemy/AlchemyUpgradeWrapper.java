package com.huziyang.sophisticatedadditions.alchemy;

import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.init.ModDataComponents;
import com.huziyang.sophisticatedadditions.mixin.ZombieVillagerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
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
		List<AlchemyFilterEntry> stored = upgrade.getOrDefault(ModDataComponents.ALCHEMY_FILTERS.get(), List.of());
		int needed = upgradeItem.getFilterSlotCount();
		if (stored.size() >= needed) {
			return stored;
		}
		List<AlchemyFilterEntry> expanded = new ArrayList<>(stored);
		while (expanded.size() < needed) {
			expanded.add(new AlchemyFilterEntry(ItemStack.EMPTY, AlchemyCondition.NEVER, -1.0F));
		}
		return expanded;
	}

	private void storeEntries(List<AlchemyFilterEntry> entries) {
		upgrade.set(ModDataComponents.ALCHEMY_FILTERS.get(), List.copyOf(entries));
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
			if (ItemStack.isSameItemSameComponents(entry.filter(), stack)) {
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
			int scanRange = Config.ALCHEMY_SCAN_RANGE.getAsInt();
			for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(scanRange), this::isTargetAllowed)) {
				tryUseOn(candidate);
				if (consuming) {
					break;
				}
			}
		}
		if (!consuming) {
			nextScanTick = level.getGameTime() + Config.ALCHEMY_SCAN_INTERVAL_TICKS.getAsInt();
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
				ItemStack leftover = inventory.insertItem(remainder, false);
				if (!leftover.isEmpty()) {
					Block.popResource(level, target.blockPosition(), leftover);
				}
			}
		}
		nextScanTick = level.getGameTime() + Config.ALCHEMY_SCAN_INTERVAL_TICKS.getAsInt();
	}

	private ItemStack applyConsumedItem(Level level, LivingEntity target, ItemStack single) {
		if (single.is(Items.SPLASH_POTION)) {
			PotionContents contents = single.get(DataComponents.POTION_CONTENTS);
			level.playSound(null, target.getX() + target.getBbWidth() / 2.0D, target.getY(), target.getZ() + target.getBbWidth() / 2.0D,
					SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
			if (contents != null) {
				contents.applyToLivingEntity(target, 1.0F);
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
				int useTicks = candidate.getUseDuration(target);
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
		if (filter.is(Items.OMINOUS_BOTTLE)) {
			return !target.hasEffect(MobEffects.BAD_OMEN);
		}
		PotionContents potion = filter.get(DataComponents.POTION_CONTENTS);
		if (potion != null && potion.hasEffects()) {
			return potionNeedsEffect(target, potion);
		}
		if (filter.is(Items.GOLDEN_APPLE)) {
			if (target instanceof ZombieVillager villager) {
				return !villager.isConverting() && villager.hasEffect(MobEffects.WEAKNESS);
			}
			return target instanceof Player && consumableWouldHelp(target, filter);
		}
		return target instanceof Player && consumableWouldHelp(target, filter);
	}

	private boolean potionNeedsEffect(LivingEntity target, PotionContents potion) {
		boolean requireAnyMissing = shouldMatchAllEffects();
		for (MobEffectInstance instance : potion.getAllEffects()) {
			boolean active = targetHasEffect(target, instance.getEffect(), instance.getAmplifier());
			if (requireAnyMissing ? !active : active) {
				return requireAnyMissing;
			}
		}
		return !requireAnyMissing;
	}

	private boolean consumableWouldHelp(LivingEntity target, ItemStack filter) {
		Consumable consumable = filter.get(DataComponents.CONSUMABLE);
		if (consumable == null) {
			return false;
		}
		boolean requireAnyMissing = shouldMatchAllEffects();
		for (ConsumeEffect effect : consumable.onConsumeEffects()) {
			if (effect instanceof ApplyStatusEffectsConsumeEffect apply) {
				return statusEffectsMissing(target, apply.effects(), requireAnyMissing);
			}
			if (effect instanceof ClearAllStatusEffectsConsumeEffect) {
				return true;
			}
			if (effect instanceof RemoveStatusEffectsConsumeEffect remove) {
				return anyStatusEffectPresent(target, remove.effects(), requireAnyMissing);
			}
		}
		return false;
	}

	private boolean targetHasEffect(LivingEntity target, Holder<MobEffect> effect, int amplifier) {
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

	private boolean anyStatusEffectPresent(LivingEntity target, net.minecraft.core.HolderSet<MobEffect> effects, boolean requireAllPresent) {
		for (Holder<MobEffect> effect : effects) {
			boolean present = target.hasEffect(effect);
			if (requireAllPresent && !present) {
				return false;
			}
			if (!requireAllPresent && present) {
				return true;
			}
		}
		return requireAllPresent;
	}

	private boolean matchesFilter(ItemStack stack, ItemStack filter) {
		if (shouldMatchAllEffects() && shouldMatchEffectDuration() && shouldMatchEffectAmplifier()) {
			return ItemStack.isSameItemSameComponents(filter, stack);
		}
		PotionContents stackPotions = stack.get(DataComponents.POTION_CONTENTS);
		PotionContents filterPotions = filter.get(DataComponents.POTION_CONTENTS);
		if (stackPotions == null || filterPotions == null || !stackPotions.hasEffects() || !filterPotions.hasEffects()) {
			return ItemStack.isSameItemSameComponents(filter, stack);
		}
		for (MobEffectInstance wanted : filterPotions.getAllEffects()) {
			if (!containsMatchingEffect(stackPotions, wanted)) {
				return false;
			}
			if (!shouldMatchAllEffects()) {
				return true;
			}
		}
		return true;
	}

	private boolean containsMatchingEffect(PotionContents contents, MobEffectInstance wanted) {
		for (MobEffectInstance candidate : contents.getAllEffects()) {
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
		if (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.OMINOUS_BOTTLE) || stack.is(Items.GOLDEN_APPLE)) {
			return true;
		}
		Consumable consumable = stack.get(DataComponents.CONSUMABLE);
		if (consumable == null) {
			return false;
		}
		for (ConsumeEffect effect : consumable.onConsumeEffects()) {
			if (effect instanceof ClearAllStatusEffectsConsumeEffect || effect instanceof RemoveStatusEffectsConsumeEffect
					|| effect instanceof ApplyStatusEffectsConsumeEffect) {
				return true;
			}
		}
		return false;
	}

	private AlchemyCondition pickInitialCondition(ItemStack filter) {
		if (filter.is(Items.OMINOUS_BOTTLE)) {
			return AlchemyCondition.ALWAYS;
		}
		PotionContents potion = filter.get(DataComponents.POTION_CONTENTS);
		if (potion != null && potion.hasEffects()) {
			for (MobEffectInstance instance : potion.getAllEffects()) {
				return conditionForEffect(instance.getEffect());
			}
			return AlchemyCondition.NEVER;
		}
		Consumable consumable = filter.get(DataComponents.CONSUMABLE);
		if (consumable == null) {
			return AlchemyCondition.NEVER;
		}
		for (ConsumeEffect effect : consumable.onConsumeEffects()) {
			if (effect instanceof ClearAllStatusEffectsConsumeEffect || effect instanceof RemoveStatusEffectsConsumeEffect) {
				return AlchemyCondition.NEGATIVE_EFFECT;
			}
			if (effect instanceof ApplyStatusEffectsConsumeEffect apply) {
				return apply.effects().isEmpty() ? AlchemyCondition.NEVER : conditionForEffect(apply.effects().getFirst().getEffect());
			}
		}
		return AlchemyCondition.NEVER;
	}

	private static final java.util.Map<Holder<MobEffect>, AlchemyCondition> EFFECT_CONDITIONS = java.util.Map.of(
			MobEffects.WATER_BREATHING, AlchemyCondition.UNDER_WATER,
			MobEffects.INSTANT_HEALTH, AlchemyCondition.HURT,
			MobEffects.REGENERATION, AlchemyCondition.HURT,
			MobEffects.FIRE_RESISTANCE, AlchemyCondition.ON_FIRE,
			MobEffects.SPEED, AlchemyCondition.SPRINTING,
			MobEffects.HASTE, AlchemyCondition.MINING,
			MobEffects.SLOW_FALLING, AlchemyCondition.FALLING);

	private static AlchemyCondition conditionForEffect(Holder<MobEffect> effect) {
		return EFFECT_CONDITIONS.getOrDefault(effect, AlchemyCondition.ALWAYS);
	}

	public boolean shouldMatchAllEffects() {
		return upgrade.getOrDefault(ModDataComponents.ALCHEMY_MATCH_ALL.get(), true);
	}

	public void setMatchAllEffects(boolean value) {
		upgrade.set(ModDataComponents.ALCHEMY_MATCH_ALL.get(), value);
		save();
	}

	public boolean shouldMatchEffectDuration() {
		return upgrade.getOrDefault(ModDataComponents.ALCHEMY_MATCH_DURATION.get(), true);
	}

	public void setMatchEffectDuration(boolean value) {
		upgrade.set(ModDataComponents.ALCHEMY_MATCH_DURATION.get(), value);
		save();
	}

	public boolean shouldMatchEffectAmplifier() {
		return upgrade.getOrDefault(ModDataComponents.ALCHEMY_MATCH_AMPLIFIER.get(), true);
	}

	public void setMatchEffectAmplifier(boolean value) {
		upgrade.set(ModDataComponents.ALCHEMY_MATCH_AMPLIFIER.get(), value);
		save();
	}

	public AlchemyEntityMatch getEntityMatch() {
		return AlchemyEntityMatch.fromName(upgrade.getOrDefault(ModDataComponents.ALCHEMY_ENTITY_MATCH.get(), AlchemyEntityMatch.PLAYERS_AND_ENTITIES.name()));
	}

	public void setEntityMatch(AlchemyEntityMatch entityMatch) {
		upgrade.set(ModDataComponents.ALCHEMY_ENTITY_MATCH.get(), entityMatch.name());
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
		public boolean isItemValid(int slot, ItemStack stack) {
			return stack.isEmpty() || isValidAlchemyItem(stack);
		}
	}
}
