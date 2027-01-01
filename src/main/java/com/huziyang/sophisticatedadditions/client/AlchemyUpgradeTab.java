package com.huziyang.sophisticatedadditions.client;

import com.huziyang.sophisticatedadditions.alchemy.AlchemyCondition;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyEntityMatch;
import com.huziyang.sophisticatedadditions.alchemy.AlchemyUpgradeContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinition;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinitions;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ToggleButton;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.UV;

import java.util.List;
import java.util.Map;

public class AlchemyUpgradeTab extends UpgradeSettingsTab<AlchemyUpgradeContainer> {
	private static final int FIRST_ROW = 24;
	private static final int COLUMN_WIDTH = 48;
	private static final int ROW_HEIGHT = 22;

	public static final ButtonDefinition.Toggle<AlchemyCondition> CONDITION = ButtonDefinitions.createToggleButtonDefinition(Map.of(
			AlchemyCondition.NEVER, state(16, 0, "alchemy_condition_never"),
			AlchemyCondition.ALWAYS, state(0, 0, "alchemy_condition_always"),
			AlchemyCondition.ON_FIRE, state(64, 48, "alchemy_condition_on_fire"),
			AlchemyCondition.UNDER_WATER, state(128, 48, "alchemy_condition_under_water"),
			AlchemyCondition.FALLING, state(32, 32, "alchemy_condition_falling"),
			AlchemyCondition.SPRINTING, state(80, 32, "alchemy_condition_sprinting"),
			AlchemyCondition.NEGATIVE_EFFECT, state(112, 16, "alchemy_condition_negative_effect"),
			AlchemyCondition.MINING, state(64, 64, "alchemy_condition_mining"),
			AlchemyCondition.HURT, state(96, 16, "alchemy_condition_hurt")));

	public static final ButtonDefinition.Toggle<Boolean> ANY_EFFECT_MISSING = ButtonDefinitions.createToggleButtonDefinition(Map.of(
			true, state(16, 80, "any_effect_missing"),
			false, state(0, 80, "all_effects_missing")));

	public static final ButtonDefinition.Toggle<Boolean> MATCH_DURATION = ButtonDefinitions.createToggleButtonDefinition(Map.of(
			true, state(0, 16, "match_duration"),
			false, state(16, 16, "ignore_duration")));

	public static final ButtonDefinition.Toggle<Boolean> MATCH_AMPLIFIER = ButtonDefinitions.createToggleButtonDefinition(Map.of(
			true, state(96, 32, "match_amplifier"),
			false, state(112, 32, "ignore_amplifier")));

	public static final ButtonDefinition.Toggle<AlchemyEntityMatch> ENTITY_MATCH = ButtonDefinitions.createToggleButtonDefinition(Map.of(
			AlchemyEntityMatch.ENTITIES, state(128, 64, "entity_match_entities"),
			AlchemyEntityMatch.PLAYERS_AND_ENTITIES, state(128, 64, "entity_match_players_and_entities"),
			AlchemyEntityMatch.PLAYERS, state(128, 64, "entity_match_players")));

	private final int columns;

	protected AlchemyUpgradeTab(AlchemyUpgradeContainer container, Position position, StorageScreenBase<?> screen, Component label, Component closedTooltip, boolean advanced) {
		super(container, position, screen, label, closedTooltip);
		columns = 2;
		for (int i = 0; i < container.getSlots().size(); i++) {
			int slot = i;
			addHideableChild(new ToggleButton<>(new Position(buttonX(i), buttonY(i)), CONDITION,
					button -> getContainer().toggleCondition(slot), () -> getContainer().getCondition(slot)) {
				@Override
				protected List<Component> getTooltip(ToggleButton.StateData data) {
					if (getContainer().hasNoFilter(slot)) {
						return List.of();
					}
					if (getContainer().getCondition(slot) == AlchemyCondition.HURT) {
						float value = getContainer().getValue(slot);
						if (value <= 0.0F) {
							value = AlchemyCondition.HURT.defaultValue();
						}
						int percent = Math.round(value * 100.0F);
						return List.of(Component.translatable("gui.sophisticatedadditions.upgrades.buttons.alchemy_condition_hurt", percent + "%"));
					}
					return super.getTooltip(data);
				}
			});
		}
		if (advanced) {
			int toggleY = FIRST_ROW + rows() * ROW_HEIGHT + 4;
			addHideableChild(new ToggleButton<>(new Position(x + 3, y + toggleY), ANY_EFFECT_MISSING, button -> getContainer().toggleMatchAll(), () -> getContainer().shouldMatchAll()));
			addHideableChild(new ToggleButton<>(new Position(x + 21, y + toggleY), MATCH_DURATION, button -> getContainer().toggleMatchDuration(), () -> getContainer().shouldMatchDuration()));
			addHideableChild(new ToggleButton<>(new Position(x + 39, y + toggleY), MATCH_AMPLIFIER, button -> getContainer().toggleMatchAmplifier(), () -> getContainer().shouldMatchAmplifier()));
			addHideableChild(new ToggleButton<>(new Position(x + 57, y + toggleY), ENTITY_MATCH, button -> getContainer().toggleEntityMatch(), () -> getContainer().getEntityMatch()));
		}
	}

	private int rows() {
		return Math.max(1, (getContainer().getSlots().size() + columns - 1) / columns);
	}

	private int slotX(int index) {
		return x + 4 + (index % columns) * COLUMN_WIDTH;
	}

	private int slotY(int index) {
		return y + FIRST_ROW + 1 + (index / columns) * ROW_HEIGHT;
	}

	private int buttonX(int index) {
		return x + 22 + (index % columns) * COLUMN_WIDTH;
	}

	private int buttonY(int index) {
		return y + FIRST_ROW + (index / columns) * ROW_HEIGHT;
	}

	private static ToggleButton.StateData state(int u, int v, String key) {
		return GuiHelper.getButtonStateData(new UV(u, v), AdditionsTranslation.INSTANCE.translUpgradeButton(key), Dimension.SQUARE_16, new Position(1, 1));
	}

	@Override
	protected void moveSlotsToTab() {
		int index = 0;
		for (Slot slot : getContainer().getSlots()) {
			screen.setSlotPosition(slot, slotX(index) - screen.getLeftX(), slotY(index) - screen.getTopY());
			index++;
		}
	}

	@Override
	protected void renderBg(GuiGraphicsExtractor graphics, Minecraft minecraft, int mouseX, int mouseY) {
		super.renderBg(graphics, minecraft, mouseX, mouseY);
		if (getContainer().isOpen()) {
			for (Slot slot : getContainer().getSlots()) {
				GuiHelper.renderSlotsBackground(graphics, screen.getLeftX() + screen.getSlotX(slot) - 1,
						screen.getTopY() + screen.getSlotY(slot) - 1, 1, 1);
			}
		}
	}

	public static class Basic extends AlchemyUpgradeTab {
		public Basic(AlchemyUpgradeContainer container, Position position, StorageScreenBase<?> screen) {
			super(container, position, screen, AdditionsTranslation.INSTANCE.translUpgrade("alchemy"), AdditionsTranslation.INSTANCE.translUpgradeTooltip("alchemy"), false);
		}
	}

	public static class Advanced extends AlchemyUpgradeTab {
		public Advanced(AlchemyUpgradeContainer container, Position position, StorageScreenBase<?> screen) {
			super(container, position, screen, AdditionsTranslation.INSTANCE.translUpgrade("advanced_alchemy"), AdditionsTranslation.INSTANCE.translUpgradeTooltip("advanced_alchemy"), true);
		}
	}
}
