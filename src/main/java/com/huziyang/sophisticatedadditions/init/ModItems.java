package com.huziyang.sophisticatedadditions.init;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeItem;
import com.huziyang.sophisticatedadditions.mobcatcher.MobCatcherUpgradeItem;
import com.huziyang.sophisticatedadditions.sleeping.SleepingUpgradeItem;
import com.huziyang.sophisticatedadditions.stack.StackConversionItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.platform.DeferredHolder;
import net.p3pp3rf1y.sophisticatedcore.platform.DeferredRegister;
import net.p3pp3rf1y.sophisticatedcore.platform.RegistryRegistrationContext;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;

import java.util.function.Supplier;

public class ModItems {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, SophisticatedAdditions.MOD_ID);
	private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SophisticatedAdditions.MOD_ID);

	private static final IUpgradeCountLimitConfig UNLIMITED = new IUpgradeCountLimitConfig() {
		@Override
		public int getMaxUpgradesPerStorage(String storageType, net.minecraft.resources.Identifier upgradeRegistryName) {
			return Integer.MAX_VALUE;
		}

		@Override
		public int getMaxUpgradesInGroupPerStorage(String storageType, net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup upgradeGroup) {
			return Integer.MAX_VALUE;
		}
	};

	public static final DeferredHolder<Item, AlchemyUpgradeItem> ALCHEMY_UPGRADE = ITEMS.register("alchemy_upgrade",
			() -> new AlchemyUpgradeItem(UNLIMITED, false, 4));
	public static final DeferredHolder<Item, AlchemyUpgradeItem> ADVANCED_ALCHEMY_UPGRADE = ITEMS.register("advanced_alchemy_upgrade",
			() -> new AlchemyUpgradeItem(UNLIMITED, true, 8));
	public static final DeferredHolder<Item, MobCatcherUpgradeItem> MOB_CATCHER_UPGRADE = ITEMS.register("mob_catcher_upgrade",
			() -> new MobCatcherUpgradeItem(UNLIMITED, false));
	public static final DeferredHolder<Item, MobCatcherUpgradeItem> ADVANCED_MOB_CATCHER_UPGRADE = ITEMS.register("advanced_mob_catcher_upgrade",
			() -> new MobCatcherUpgradeItem(UNLIMITED, true));
	public static final DeferredHolder<Item, SleepingUpgradeItem> SLEEPING_UPGRADE = ITEMS.register("sleeping_upgrade",
			() -> new SleepingUpgradeItem(UNLIMITED));
	public static final DeferredHolder<Item, BlockItem> SLEEPING_BAG = ITEMS.register("sleeping_bag",
			() -> new BlockItem(ModBlocks.SLEEPING_BAG.get(), RegistryRegistrationContext.itemProperties()));

	private static DeferredHolder<Item, StackConversionItem> conversion(String id, int source, int target) {
		return ITEMS.register(id, () -> new StackConversionItem(source, target));
	}

	public static final DeferredHolder<Item, StackConversionItem> STARTER_TO_1 = conversion("stack_upgrade_starter_to_tier_1", 0, 1);
	public static final DeferredHolder<Item, StackConversionItem> STARTER_TO_2 = conversion("stack_upgrade_starter_to_tier_2", 0, 2);
	public static final DeferredHolder<Item, StackConversionItem> STARTER_TO_3 = conversion("stack_upgrade_starter_to_tier_3", 0, 3);
	public static final DeferredHolder<Item, StackConversionItem> STARTER_TO_4 = conversion("stack_upgrade_starter_to_tier_4", 0, 4);
	public static final DeferredHolder<Item, StackConversionItem> TIER_1_TO_2 = conversion("stack_upgrade_tier_1_to_tier_2", 1, 2);
	public static final DeferredHolder<Item, StackConversionItem> TIER_1_TO_3 = conversion("stack_upgrade_tier_1_to_tier_3", 1, 3);
	public static final DeferredHolder<Item, StackConversionItem> TIER_1_TO_4 = conversion("stack_upgrade_tier_1_to_tier_4", 1, 4);
	public static final DeferredHolder<Item, StackConversionItem> TIER_2_TO_3 = conversion("stack_upgrade_tier_2_to_tier_3", 2, 3);
	public static final DeferredHolder<Item, StackConversionItem> TIER_2_TO_4 = conversion("stack_upgrade_tier_2_to_tier_4", 2, 4);
	public static final DeferredHolder<Item, StackConversionItem> TIER_3_TO_4 = conversion("stack_upgrade_tier_3_to_tier_4", 3, 4);

	public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ALCHEMY_UPGRADE.get()))
			.title(Component.translatable("itemGroup.sophisticatedadditions"))
			.displayItems((params, output) -> ITEMS.getEntries().forEach(holder -> {
				if (holder.get() != SLEEPING_BAG.get()) {
					output.accept(new ItemStack(holder.get()));
				}
			}))
			.build());

	private ModItems() {
	}

	public static void registerHandlers() {
		ITEMS.register();
		TABS.register();
	}
}
