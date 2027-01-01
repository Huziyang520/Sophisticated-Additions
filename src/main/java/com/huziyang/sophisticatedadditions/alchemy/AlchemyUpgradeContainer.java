package com.huziyang.sophisticatedadditions.alchemy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.FilterSlotItemHandler;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

public class AlchemyUpgradeContainer extends UpgradeContainerBase<AlchemyUpgradeWrapper, AlchemyUpgradeContainer> {
	private static final String TAG_CONDITION = "alchemy_condition";
	private static final String TAG_SLOT = "alchemy_slot";
	private static final String TAG_VALUE = "alchemy_value";
	private static final String TAG_MATCH_ALL = "alchemy_match_all";
	private static final String TAG_MATCH_DURATION = "alchemy_match_duration";
	private static final String TAG_MATCH_AMPLIFIER = "alchemy_match_amplifier";
	private static final String TAG_ENTITY_MATCH = "alchemy_entity_match";

	public AlchemyUpgradeContainer(Player player, int containerId, AlchemyUpgradeWrapper wrapper, UpgradeContainerType<AlchemyUpgradeWrapper, AlchemyUpgradeContainer> type) {
		super(player, containerId, wrapper, type);
		for (int i = 0; i < wrapper.getFilterHandler().getSlotCount(); i++) {
			slots.add(new FilterSlotItemHandler(() -> upgradeWrapper.getFilterHandler(), i, -100, -100) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return stack.isEmpty() || upgradeWrapper.isValidAlchemyItem(stack);
				}
			});
		}
	}

	@Override
	public void handlePacket(CompoundTag data) {
		if (data.contains(TAG_CONDITION)) {
			int slot = data.getIntOr(TAG_SLOT, 0);
			if (slot >= 0 && slot < getSlots().size()) {
				AlchemyCondition condition = AlchemyCondition.fromName(data.getStringOr(TAG_CONDITION, AlchemyCondition.NEVER.getSerializedName()));
				upgradeWrapper.setConditionValue(slot, condition, data.getFloatOr(TAG_VALUE, condition.defaultValue()));
			}
			return;
		}
		if (data.contains(TAG_MATCH_ALL)) {
			upgradeWrapper.setMatchAllEffects(data.getBooleanOr(TAG_MATCH_ALL, true));
			return;
		}
		if (data.contains(TAG_MATCH_DURATION)) {
			upgradeWrapper.setMatchEffectDuration(data.getBooleanOr(TAG_MATCH_DURATION, true));
			return;
		}
		if (data.contains(TAG_MATCH_AMPLIFIER)) {
			upgradeWrapper.setMatchEffectAmplifier(data.getBooleanOr(TAG_MATCH_AMPLIFIER, true));
			return;
		}
		if (data.contains(TAG_ENTITY_MATCH)) {
			upgradeWrapper.setEntityMatch(AlchemyEntityMatch.fromName(data.getStringOr(TAG_ENTITY_MATCH, AlchemyEntityMatch.PLAYERS_AND_ENTITIES.name())));
		}
	}

	public AlchemyCondition getCondition(int slot) {
		return upgradeWrapper.getCondition(slot);
	}

	public float getValue(int slot) {
		return upgradeWrapper.getValue(slot);
	}

	public boolean hasNoFilter(int slot) {
		return upgradeWrapper.hasNoFilter(slot);
	}

	public void toggleCondition(int slot) {
		if (hasNoFilter(slot)) {
			return;
		}
		AlchemyCondition next = upgradeWrapper.getCondition(slot).next();
		float value = next.defaultValue();
		upgradeWrapper.setConditionValue(slot, next, value);
		sendConditionUpdate(slot, next, value);
	}

	public void setValue(int slot, float value) {
		AlchemyCondition condition = upgradeWrapper.getCondition(slot);
		upgradeWrapper.setConditionValue(slot, condition, value);
		sendConditionUpdate(slot, condition, value);
	}

	private void sendConditionUpdate(int slot, AlchemyCondition condition, float value) {
		sendDataToServer(() -> {
			CompoundTag tag = new CompoundTag();
			tag.putInt(TAG_SLOT, slot);
			tag.putString(TAG_CONDITION, condition.getSerializedName());
			tag.putFloat(TAG_VALUE, value);
			return tag;
		});
	}

	public void toggleMatchAll() {
		boolean next = !upgradeWrapper.shouldMatchAllEffects();
		upgradeWrapper.setMatchAllEffects(next);
		sendBooleanToServer(TAG_MATCH_ALL, next);
	}

	public boolean shouldMatchAll() {
		return upgradeWrapper.shouldMatchAllEffects();
	}

	public void toggleMatchDuration() {
		boolean next = !upgradeWrapper.shouldMatchEffectDuration();
		upgradeWrapper.setMatchEffectDuration(next);
		sendBooleanToServer(TAG_MATCH_DURATION, next);
	}

	public boolean shouldMatchDuration() {
		return upgradeWrapper.shouldMatchEffectDuration();
	}

	public void toggleMatchAmplifier() {
		boolean next = !upgradeWrapper.shouldMatchEffectAmplifier();
		upgradeWrapper.setMatchEffectAmplifier(next);
		sendBooleanToServer(TAG_MATCH_AMPLIFIER, next);
	}

	public boolean shouldMatchAmplifier() {
		return upgradeWrapper.shouldMatchEffectAmplifier();
	}

	public void toggleEntityMatch() {
		AlchemyEntityMatch next = upgradeWrapper.getEntityMatch().next();
		upgradeWrapper.setEntityMatch(next);
		sendDataToServer(() -> {
			CompoundTag tag = new CompoundTag();
			tag.putString(TAG_ENTITY_MATCH, next.name());
			return tag;
		});
	}

	public AlchemyEntityMatch getEntityMatch() {
		return upgradeWrapper.getEntityMatch();
	}
}
