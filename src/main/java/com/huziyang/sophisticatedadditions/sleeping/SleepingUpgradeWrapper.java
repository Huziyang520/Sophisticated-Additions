package com.huziyang.sophisticatedadditions.sleeping;

import com.huziyang.sophisticatedadditions.init.ModBlocks;
import com.huziyang.sophisticatedadditions.util.StateData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.SophisticatedCore;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

import java.util.function.Consumer;

public class SleepingUpgradeWrapper extends UpgradeWrapperBase<SleepingUpgradeWrapper, SleepingUpgradeItem> {
	private static final String BAG_POS = "bagPos";
	private static final String BAG_DIM = "bagDim";

	public SleepingUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
		super(storageWrapper, upgrade, upgradeSaveHandler);
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

	@Override
	public boolean canBeDisabled() {
		return false;
	}

	@Override
	public void setEnabled(boolean enabled) {
	}

	public boolean isKeyInteractionEnabled() {
		return StateData.getBoolean(upgrade, "keyInteraction", true);
	}

	public void setKeyInteractionEnabled(boolean enabled) {
		StateData.setBoolean(upgrade, "keyInteraction", enabled);
		save();
	}

	public boolean hasBag() {
		return StateData.read(upgrade).contains(BAG_POS);
	}

	public BlockPos getBagPos() {
		return BlockPos.of(StateData.read(upgrade).getLongOr(BAG_POS, 0L));
	}

	public String getBagDimension() {
		return StateData.read(upgrade).getStringOr(BAG_DIM, "");
	}

	public void setBag(ResourceKey<Level> dimension, BlockPos pos) {
		CompoundTag state = StateData.read(upgrade);
		state.putLong(BAG_POS, pos.asLong());
		state.putString(BAG_DIM, dimension.identifier().toString());
		StateData.write(upgrade, state);
		save();
	}

	public void clearBag() {
		CompoundTag state = StateData.read(upgrade);
		state.remove(BAG_POS);
		state.remove(BAG_DIM);
		StateData.write(upgrade, state);
		save();
	}

	public boolean isBagPresentInWorld() {
		if (!hasBag()) {
			return false;
		}
		MinecraftServer server = SophisticatedCore.getCurrentServer();
		if (server == null) {
			return false;
		}
		ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, Identifier.parse(getBagDimension()));
		ServerLevel level = server.getLevel(dimension);
		return level != null && level.getBlockState(getBagPos()).is(ModBlocks.SLEEPING_BAG.get());
	}
}
