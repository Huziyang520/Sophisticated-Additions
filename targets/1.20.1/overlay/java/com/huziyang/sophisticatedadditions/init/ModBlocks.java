package com.huziyang.sophisticatedadditions.init;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import com.huziyang.sophisticatedadditions.sleeping.SleepingBagBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public class ModBlocks {
	public static class Holder<T extends Block> implements Supplier<T> {
		private final T block;

		private Holder(T block) {
			this.block = block;
		}

		@Override
		public T get() {
			return block;
		}
	}

	public static final Holder<SleepingBagBlock> SLEEPING_BAG = new Holder<>(Registry.register(BuiltInRegistries.BLOCK,
			SophisticatedAdditions.id("sleeping_bag"),
			new SleepingBagBlock(BlockBehaviour.Properties.of().strength(0.4F).noOcclusion())));

	private ModBlocks() {
	}

	public static void registerHandlers() {
	}
}
