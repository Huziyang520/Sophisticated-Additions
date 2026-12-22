package com.huziyang.sophisticatedadditions.sleeping;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

public class SleepingUpgradeContainer extends UpgradeContainerBase<SleepingUpgradeWrapper, SleepingUpgradeContainer> {
	private static final String DATA_ACTION = "action";
	private static final String DATA_KEY_INTERACTION = "keyInteraction";

	public SleepingUpgradeContainer(Player player, int containerId, SleepingUpgradeWrapper wrapper, UpgradeContainerType<SleepingUpgradeWrapper, SleepingUpgradeContainer> type) {
		super(player, containerId, wrapper, type);
	}

	@Override
	public void handlePacket(CompoundTag data) {
		if (data.getBooleanOr(DATA_ACTION, false)) {
			SleepingUpgradeHelper.handleGuiAction(player, upgradeWrapper);
		} else if (data.contains(DATA_KEY_INTERACTION)) {
			upgradeWrapper.setKeyInteractionEnabled(data.getBooleanOr(DATA_KEY_INTERACTION, true));
		}
	}

	public void performAction() {
		sendBooleanToServer(DATA_ACTION, true);
	}

	public boolean hasBag() {
		return upgradeWrapper.hasBag();
	}

	public boolean isKeyInteractionEnabled() {
		return upgradeWrapper.isKeyInteractionEnabled();
	}

	public void toggleKeyInteraction() {
		upgradeWrapper.setKeyInteractionEnabled(!upgradeWrapper.isKeyInteractionEnabled());
		sendBooleanToServer(DATA_KEY_INTERACTION, upgradeWrapper.isKeyInteractionEnabled());
	}
}
