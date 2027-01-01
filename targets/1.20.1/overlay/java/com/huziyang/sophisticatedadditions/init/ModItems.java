package com.huziyang.sophisticatedadditions.init;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeItem;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherUpgradeItem;
import com.huziyang.sophisticatedadditions.sleeping.SleepingUpgradeItem;
import com.huziyang.sophisticatedadditions.stack.StackConversionItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModItems {
	public static class Holder<T extends Item> implements Supplier<T> {
		private final T item;
		private final ResourceLocation id;

		private Holder(T item, String name) {
			this.item = item;
			this.id = ResourceLocation.fromNamespaceAndPath(SophisticatedAdditions.MOD_ID, name);
		}

		@Override
		public T get() {
			return item;
		}

		public ResourceLocation getId() {
			return id;
		}
	}

	private static final List<Item> ALL_ITEMS = new ArrayList<>();

	private static final IUpgradeCountLimitConfig UNLIMITED = new IUpgradeCountLimitConfig() {
		@Override
		public int getMaxUpgradesPerStorage(String storageType, ResourceLocation upgradeRegistryName) {
			return Integer.MAX_VALUE;
		}

		@Override
		public int getMaxUpgradesInGroupPerStorage(String storageType, net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup upgradeGroup) {
			return Integer.MAX_VALUE;
		}
	};

	private static <T extends Item> Holder<T> register(String name, Supplier<T> factory) {
		T item = Registry.register(BuiltInRegistries.ITEM, SophisticatedAdditions.id(name), factory.get());
		ALL_ITEMS.add(item);
		return new Holder<>(item, name);
	}

	public static final Holder<AlchemyUpgradeItem> ALCHEMY_UPGRADE = register("alchemy_upgrade",
			() -> new AlchemyUpgradeItem(UNLIMITED, false, 4));
	public static final Holder<AlchemyUpgradeItem> ADVANCED_ALCHEMY_UPGRADE = register("advanced_alchemy_upgrade",
			() -> new AlchemyUpgradeItem(UNLIMITED, true, 8));
	public static final Holder<MobCatcherUpgradeItem> MOB_CATCHER_UPGRADE = register("mob_catcher_upgrade",
			() -> new MobCatcherUpgradeItem(UNLIMITED, false));
	public static final Holder<MobCatcherUpgradeItem> ADVANCED_MOB_CATCHER_UPGRADE = register("advanced_mob_catcher_upgrade",
			() -> new MobCatcherUpgradeItem(UNLIMITED, true));
	public static final Holder<SleepingUpgradeItem> SLEEPING_UPGRADE = register("sleeping_upgrade",
			() -> new SleepingUpgradeItem(UNLIMITED));
	public static final Holder<BlockItem> SLEEPING_BAG = register("sleeping_bag",
			() -> new BlockItem(ModBlocks.SLEEPING_BAG.get(), new Item.Properties()));

	private static Holder<StackConversionItem> conversion(String id, int source, int target) {
		return register(id, () -> new StackConversionItem(source, target));
	}

	public static final Holder<StackConversionItem> STARTER_TO_1 = conversion("stack_upgrade_starter_to_tier_1", 0, 1);
	public static final Holder<StackConversionItem> STARTER_TO_2 = conversion("stack_upgrade_starter_to_tier_2", 0, 2);
	public static final Holder<StackConversionItem> STARTER_TO_3 = conversion("stack_upgrade_starter_to_tier_3", 0, 3);
	public static final Holder<StackConversionItem> STARTER_TO_4 = conversion("stack_upgrade_starter_to_tier_4", 0, 4);
	public static final Holder<StackConversionItem> TIER_1_TO_2 = conversion("stack_upgrade_tier_1_to_tier_2", 1, 2);
	public static final Holder<StackConversionItem> TIER_1_TO_3 = conversion("stack_upgrade_tier_1_to_tier_3", 1, 3);
	public static final Holder<StackConversionItem> TIER_1_TO_4 = conversion("stack_upgrade_tier_1_to_tier_4", 1, 4);
	public static final Holder<StackConversionItem> TIER_2_TO_3 = conversion("stack_upgrade_tier_2_to_tier_3", 2, 3);
	public static final Holder<StackConversionItem> TIER_2_TO_4 = conversion("stack_upgrade_tier_2_to_tier_4", 2, 4);
	public static final Holder<StackConversionItem> TIER_3_TO_4 = conversion("stack_upgrade_tier_3_to_tier_4", 3, 4);

	private ModItems() {
	}

	public static List<Item> creativeTabItems() {
		List<Item> items = new ArrayList<>();
		for (Item item : ALL_ITEMS) {
			if (item != SLEEPING_BAG.get()) {
				items.add(item);
			}
		}
		return items;
	}

	public static void registerHandlers() {
	}
}
