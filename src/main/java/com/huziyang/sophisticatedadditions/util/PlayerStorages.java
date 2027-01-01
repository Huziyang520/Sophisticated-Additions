package com.huziyang.sophisticatedadditions.util;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.StorageWrapperRepository;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PlayerStorages {
	private static final Class<?> BACKPACK_ITEM_CLASS;
	private static final Method BACKPACK_FROM_STACK;

	static {
		Class<?> itemClass = null;
		Method fromStack = null;
		try {
			itemClass = Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem");
			fromStack = Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper")
					.getMethod("fromStack", ItemStack.class);
		} catch (ClassNotFoundException | NoSuchMethodException ignored) {
			itemClass = null;
			fromStack = null;
		}
		BACKPACK_ITEM_CLASS = itemClass;
		BACKPACK_FROM_STACK = fromStack;
	}

	private PlayerStorages() {
	}

	public static List<IStorageWrapper> wrappers(Player player) {
		List<IStorageWrapper> result = new ArrayList<>();
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			collect(inventory.getItem(i), result);
		}
		return result;
	}

	public static <T> List<T> upgrades(Player player, Class<T> upgradeClass) {
		List<T> result = new ArrayList<>();
		for (IStorageWrapper wrapper : wrappers(player)) {
			result.addAll(wrapper.getUpgradeHandler().getWrappersThatImplement(upgradeClass));
		}
		return result;
	}

	public static Optional<IStorageWrapper> wrapperOf(ItemStack stack) {
		if (stack.isEmpty()) {
			return Optional.empty();
		}
		Optional<IStorageWrapper> existing = StorageWrapperRepository.getExistingStorageWrapper(stack, IStorageWrapper.class);
		if (existing.isPresent()) {
			return existing;
		}
		if (BACKPACK_ITEM_CLASS == null || !BACKPACK_ITEM_CLASS.isInstance(stack.getItem())) {
			return Optional.empty();
		}
		try {
			Object wrapper = BACKPACK_FROM_STACK.invoke(null, stack);
			if (wrapper instanceof IStorageWrapper storage) {
				return Optional.of(storage);
			}
		} catch (ReflectiveOperationException | RuntimeException ignored) {
		}
		return Optional.empty();
	}

	private static void collect(ItemStack stack, List<IStorageWrapper> result) {
		if (stack.isEmpty()) {
			return;
		}
		wrapperOf(stack).ifPresent(wrapper -> {
			if (!result.contains(wrapper)) {
				result.add(wrapper);
			}
		});
	}
}
