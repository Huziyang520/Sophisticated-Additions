package com.huziyang.sophisticatedadditions.alchemy;

import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.mixin.ServerPlayerGameModeAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

import java.util.Locale;

public enum AlchemyCondition {
	NEVER,
	ALWAYS,
	UNDER_WATER,
	ON_FIRE,
	FALLING,
	MINING,
	SPRINTING,
	HURT,
	NEGATIVE_EFFECT;

	public boolean test(LivingEntity entity, float value) {
		return switch (this) {
			case NEVER -> false;
			case ALWAYS -> true;
			case UNDER_WATER -> entity.isUnderWater();
			case ON_FIRE -> entity.isOnFire();
			case FALLING -> entity.fallDistance > 2.0D;
			case MINING -> miningBlock(entity);
			case SPRINTING -> entity.isSprinting();
			case HURT -> healthBelowThreshold(entity, value);
			case NEGATIVE_EFFECT -> hasHarmfulEffect(entity);
		};
	}

	private static boolean miningBlock(LivingEntity entity) {
		return entity instanceof ServerPlayer player
				&& player.gameMode instanceof ServerPlayerGameModeAccessor accessor
				&& accessor.sophisticatedAdditions$isDestroyingBlock();
	}

	private static boolean healthBelowThreshold(LivingEntity entity, float threshold) {
		float current = entity.getHealth();
		float maximum = entity.getMaxHealth();
		return current > 0.0F && current < maximum && current / maximum < threshold;
	}

	private static boolean hasHarmfulEffect(LivingEntity entity) {
		return entity.getActiveEffects().stream().anyMatch(instance -> instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL);
	}

	public float defaultValue() {
		return this == HURT ? (float) Config.ALCHEMY_HURT_DEFAULT_THRESHOLD.getAsDouble() : -1.0F;
	}

	public AlchemyCondition next() {
		AlchemyCondition[] all = values();
		return all[(ordinal() + 1) % all.length];
	}

	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static AlchemyCondition fromName(String name) {
		if (name != null) {
			for (AlchemyCondition candidate : values()) {
				if (candidate.name().equalsIgnoreCase(name)) {
					return candidate;
				}
			}
		}
		return NEVER;
	}
}
