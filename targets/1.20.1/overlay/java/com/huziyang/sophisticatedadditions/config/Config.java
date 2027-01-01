package com.huziyang.sophisticatedadditions.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.IntValue MOB_CATCHER_BASIC_MAX_SLOT_COST;
	public static final ForgeConfigSpec.IntValue MOB_CATCHER_ADVANCED_MAX_SLOT_COST;
	public static final ForgeConfigSpec.DoubleValue MOB_CATCHER_HOSTILE_COST_MULTIPLIER;
	public static final ForgeConfigSpec.DoubleValue MOB_CATCHER_SIZE_COST_FACTOR;
	public static final ForgeConfigSpec.DoubleValue MOB_CATCHER_HEALTH_COST_DIVISOR;
	public static final ForgeConfigSpec.BooleanValue MOB_CATCHER_ALLOW_BOSS_CAPTURE_IN_CREATIVE;
	public static final ForgeConfigSpec.BooleanValue MOB_CATCHER_DISALLOW_INVENTORY_ENTITIES;
	public static final ForgeConfigSpec.IntValue ALCHEMY_SCAN_INTERVAL_TICKS;
	public static final ForgeConfigSpec.IntValue ALCHEMY_SCAN_RANGE;
	public static final ForgeConfigSpec.DoubleValue ALCHEMY_HURT_DEFAULT_THRESHOLD;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

		builder.comment("Mob Catcher Upgrade settings").push("mob_catcher");
		MOB_CATCHER_BASIC_MAX_SLOT_COST = builder
				.comment("Maximum slot cost a basic Mob Catcher Upgrade can hold.")
				.defineInRange("basicMaxSlotCost", 18, 1, 512);
		MOB_CATCHER_ADVANCED_MAX_SLOT_COST = builder
				.comment("Maximum slot cost an Advanced Mob Catcher Upgrade can hold.")
				.defineInRange("advancedMaxSlotCost", 72, 1, 2048);
		MOB_CATCHER_HOSTILE_COST_MULTIPLIER = builder
				.comment("Multiplier applied to the slot cost of hostile mobs.")
				.defineInRange("hostileCostMultiplier", 1.5D, 0.1D, 10.0D);
		MOB_CATCHER_SIZE_COST_FACTOR = builder
				.comment("Weight of the mob's size when calculating its slot cost.")
				.defineInRange("sizeCostFactor", 1.5D, 0.25D, 10.0D);
		MOB_CATCHER_HEALTH_COST_DIVISOR = builder
				.comment("Divisor applied to the mob's max health when calculating its slot cost.")
				.defineInRange("healthCostDivisor", 12.0D, 1.0D, 100.0D);
		MOB_CATCHER_ALLOW_BOSS_CAPTURE_IN_CREATIVE = builder
				.comment("Whether bosses can be captured while in creative mode.")
				.define("allowBossCaptureInCreative", true);
		MOB_CATCHER_DISALLOW_INVENTORY_ENTITIES = builder
				.comment("Whether mobs exposing inventories or container menus cannot be captured.")
				.define("disallowInventoryEntities", false);
		builder.pop();

		builder.comment("Alchemy Upgrade settings").push("alchemy");
		ALCHEMY_SCAN_INTERVAL_TICKS = builder
				.comment("Ticks between automatic alchemy checks.")
				.defineInRange("scanIntervalTicks", 5, 1, 200);
		ALCHEMY_SCAN_RANGE = builder
				.comment("Range in blocks to look for nearby entities when the upgrade is not worn.")
				.defineInRange("scanRange", 3, 1, 16);
		ALCHEMY_HURT_DEFAULT_THRESHOLD = builder
				.comment("Default health ratio threshold for the HURT condition.")
				.defineInRange("hurtDefaultThreshold", 0.75D, 0.01D, 1.0D);
		builder.pop();

		SPEC = builder.build();
	}

	private Config() {
	}
}
