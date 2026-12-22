package com.huziyang.sophisticatedadditions.util;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.StorageWrapperRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PlayerStorages {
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
		return StorageWrapperRepository.getExistingStorageWrapper(stack, IStorageWrapper.class);
	}

	private static void collect(ItemStack stack, List<IStorageWrapper> result) {
		if (stack.isEmpty()) {
			return;
		}
		StorageWrapperRepository.getExistingStorageWrapper(stack, IStorageWrapper.class).ifPresent(wrapper -> {
			if (!result.contains(wrapper)) {
				result.add(wrapper);
			}
		});
	}
}
