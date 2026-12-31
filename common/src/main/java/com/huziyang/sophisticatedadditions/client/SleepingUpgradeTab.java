package com.huziyang.sophisticatedadditions.client;

import com.huziyang.sophisticatedadditions.sleeping.SleepingUpgradeContainer;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinition;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ToggleButton;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.UV;

import static net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinitions.createToggleButtonDefinition;
import static net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinitions.getBooleanStateData;

public class SleepingUpgradeTab extends UpgradeSettingsTab<SleepingUpgradeContainer> {
	private static final ButtonDefinition.Toggle<Boolean> ACTION = createToggleButtonDefinition(getBooleanStateData(
			GuiHelper.getButtonStateData(new UV(96, 16), AdditionsTranslation.INSTANCE.translUpgradeButton("sleeping_pick_up"), Dimension.SQUARE_16, new Position(1, 1)),
			GuiHelper.getButtonStateData(new UV(112, 16), AdditionsTranslation.INSTANCE.translUpgradeButton("sleeping_deploy"), Dimension.SQUARE_16, new Position(1, 1))));

	private static final ButtonDefinition.Toggle<Boolean> KEY = createToggleButtonDefinition(getBooleanStateData(
			GuiHelper.getButtonStateData(new UV(96, 16), AdditionsTranslation.INSTANCE.translUpgradeButton("sleeping_key_enabled"), Dimension.SQUARE_16, new Position(1, 1)),
			GuiHelper.getButtonStateData(new UV(112, 16), AdditionsTranslation.INSTANCE.translUpgradeButton("sleeping_key_disabled"), Dimension.SQUARE_16, new Position(1, 1))));

	public SleepingUpgradeTab(SleepingUpgradeContainer container, Position position, StorageScreenBase<?> screen) {
		super(container, position, screen, AdditionsTranslation.INSTANCE.translUpgrade("sleeping"), AdditionsTranslation.INSTANCE.translUpgradeTooltip("sleeping"));
		addHideableChild(new ToggleButton<>(new Position(x + 3, y + 24), ACTION, button -> getContainer().performAction(), () -> getContainer().hasBag()));
		addHideableChild(new ToggleButton<>(new Position(x + 23, y + 24), KEY, button -> getContainer().toggleKeyInteraction(), () -> getContainer().isKeyInteractionEnabled()));
	}

	@Override
	protected void moveSlotsToTab() {
	}
}
