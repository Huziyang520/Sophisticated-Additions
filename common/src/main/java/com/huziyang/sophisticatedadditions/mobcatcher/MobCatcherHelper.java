package com.huziyang.sophisticatedadditions.mobcatcher;

import com.huziyang.sophisticatedadditions.config.Config;
import com.huziyang.sophisticatedadditions.init.ModDataComponents;
import com.huziyang.sophisticatedadditions.mixin.SlotAccessMenuInvoker;
import com.huziyang.sophisticatedadditions.util.PlayerStorages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class MobCatcherHelper {
	private static final TagKey<EntityType<?>> CAPTURING_NOT_SUPPORTED = TagKey.create(Registries.ENTITY_TYPE,
			Identifier.fromNamespaceAndPath("c", "capturing_not_supported"));
	private static final ThreadLocal<Boolean> QUERYING_SLOTS = ThreadLocal.withInitial(() -> Boolean.FALSE);

	private MobCatcherHelper() {
	}

	public static List<CapturedMob> getCapturedMobs(IStorageWrapper storage) {
		UpgradeHandler handler = storage.getUpgradeHandler();
		List<CapturedMob> result = new ArrayList<>();
		for (int slot = 0; slot < handler.getSlotCount(); slot++) {
			ItemStack stack = handler.getStackInSlot(slot);
			if (stack.getItem() instanceof MobCatcherUpgradeItem) {
				result.addAll(stack.getOrDefault(ModDataComponents.MOB_CATCHER_CAPTURED.get(), List.of()));
			}
		}
		return result;
	}

	public static Set<Integer> getOccupiedSlots(IStorageWrapper storage) {
		List<CapturedMob> mobs = getCapturedMobs(storage);
		if (mobs.isEmpty()) {
			return Set.of();
		}
		int columns = MobCatcherUpgradeWrapper.getColumns(storage);
		int total = storage.getInventoryHandler().getSlotCount();
		Set<Integer> slots = new HashSet<>();
		for (CapturedMob mob : mobs) {
			for (int dy = 0; dy < mob.height(); dy++) {
				for (int dx = 0; dx < mob.width(); dx++) {
					int occupied = mob.slot() + dy * columns + dx;
					if (occupied >= 0 && occupied < total) {
						slots.add(occupied);
					}
				}
			}
		}
		return slots;
	}

	public static boolean isSlotOccupiedByMob(IStorageWrapper storage, int slotIndex) {
		if (Boolean.TRUE.equals(QUERYING_SLOTS.get())) {
			return false;
		}
		QUERYING_SLOTS.set(Boolean.TRUE);
		try {
			List<CapturedMob> mobs = getCapturedMobs(storage);
			if (mobs.isEmpty()) {
				return false;
			}
			int columns = MobCatcherUpgradeWrapper.getColumns(storage);
			for (CapturedMob mob : mobs) {
				if (mob.isInsideSlot(slotIndex, columns)) {
					return true;
				}
			}
			return false;
		} finally {
			QUERYING_SLOTS.remove();
		}
	}

	public static CapturedMob getMobAtSlot(IStorageWrapper storage, int slotIndex) {
		List<CapturedMob> mobs = getCapturedMobs(storage);
		if (mobs.isEmpty()) {
			return null;
		}
		int columns = MobCatcherUpgradeWrapper.getColumns(storage);
		for (CapturedMob mob : mobs) {
			if (mob.isInsideSlot(slotIndex, columns)) {
				return mob;
			}
		}
		return null;
	}

	public static InteractionResult tryCapture(Player player, InteractionHand hand, LivingEntity target) {
		if (!player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		ItemStack held = player.getItemInHand(hand);
		IStorageWrapper storage = PlayerStorages.wrapperOf(held).orElse(null);
		if (storage == null) {
			return InteractionResult.PASS;
		}
		List<MobCatcherUpgradeWrapper> catchers = storage.getUpgradeHandler().getWrappersThatImplement(MobCatcherUpgradeWrapper.class);
		if (catchers.isEmpty()) {
			return InteractionResult.PASS;
		}
		if (player.level().isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		MobCatcherUpgradeWrapper catcher = catchers.stream().max(Comparator.comparing(MobCatcherUpgradeWrapper::isAdvanced)).orElse(null);
		if (catcher == null) {
			return InteractionResult.PASS;
		}
		return capture((ServerPlayer) player, storage, catcher, target);
	}

	private static InteractionResult capture(ServerPlayer player, IStorageWrapper storage, MobCatcherUpgradeWrapper catcher, LivingEntity entity) {
		String error = eligibilityError(player, entity, catcher.isAdvanced());
		if (error != null) {
			return fail(player, error);
		}
		boolean hostile = isHostile(entity);
		int cost = MobCatcherUpgradeWrapper.getSlotCost(entity, hostile);
		if (cost > catcher.getMaxSlotCost()) {
			return fail(player, "too_large");
		}
		int columns = MobCatcherUpgradeWrapper.getColumns(storage);
		int total = storage.getInventoryHandler().getSlotCount();
		int rows = (int) Math.ceil((double) total / columns);
		int[] footprint = MobCatcherUpgradeWrapper.getFootprint(entity, cost, columns, rows);
		int slot = catcher.findFreeSlot(footprint[0], footprint[1]);
		if (slot < 0) {
			player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_no_space"));
			return InteractionResult.FAIL;
		}
		ServerLevel level = (ServerLevel) player.level();
		String name = getDisplayName(entity);
		Identifier entityType = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
		CapturedMob capturedMob = new CapturedMob(UUID.randomUUID(), entityType, MobCatcherUpgradeWrapper.saveEntity(entity, level),
				slot, footprint[0], footprint[1], cost, hostile, name,
				(int) Math.ceil(entity.getHealth()), (int) Math.ceil(entity.getMaxHealth()));
		catcher.addCaptured(capturedMob);
		entity.discard();
		playSound(player, SoundEvents.ITEM_PICKUP, 0.7F, 1.2F);
		refreshSlotAccess(player);
		player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_captured", name));
		return InteractionResult.CONSUME;
	}

	private static String getDisplayName(LivingEntity entity) {
		return entity.hasCustomName() ? entity.getCustomName().getString() : entity.getType().getDescription().getString();
	}

	private static String eligibilityError(ServerPlayer player, LivingEntity entity, boolean advanced) {
		if (entity instanceof Player) {
			return "players_blocked";
		}
		if (entity instanceof EnderDragon || entity instanceof WitherBoss) {
			boolean creativeAllowed = player.isCreative() && Config.MOB_CATCHER_ALLOW_BOSS_CAPTURE_IN_CREATIVE.get();
			if (!creativeAllowed) {
				return "boss_blocked";
			}
		}
		if (entity.getType().builtInRegistryHolder().is(CAPTURING_NOT_SUPPORTED)) {
			return "blocklisted";
		}
		if (entity.isPassenger() || entity.isVehicle()) {
			return "passengers_blocked";
		}
		if (entity instanceof OwnableEntity ownable && ownable.getOwnerReference() != null
				&& !ownable.getOwnerReference().getUUID().equals(player.getUUID())) {
			return "not_owner";
		}
		if (entity instanceof Container || entity instanceof AbstractChestedHorse || entity instanceof AbstractVillager) {
			return "inventory_blocked";
		}
		if (!entity.isAlive()) {
			return "invalid_entity";
		}
		if (!advanced && isHostile(entity)) {
			return "hostile_needs_advanced";
		}
		return null;
	}

	public static boolean isHostile(LivingEntity entity) {
		return entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER;
	}

	public static boolean tryRelease(Player player, Vec3 position) {
		if (!(player.level() instanceof ServerLevel level)) {
			return false;
		}
		for (MobCatcherUpgradeWrapper catcher : PlayerStorages.upgrades(player, MobCatcherUpgradeWrapper.class)) {
			List<CapturedMob> captured = catcher.getCapturedMobs();
			if (captured.isEmpty()) {
				continue;
			}
			CapturedMob mob = captured.get(captured.size() - 1);
			if (MobCatcherUpgradeWrapper.release(level, player, mob, position)) {
				catcher.removeCaptured(mob.id());
				refreshSlotAccess(player);
				player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_released"));
				playSound(player, SoundEvents.ITEM_PICKUP, 0.7F, 1.2F);
			} else {
				player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_release_failed"));
			}
			return true;
		}
		return false;
	}

	public static void releaseFromMenu(ServerPlayer player, UUID mobId) {
		if (!(player.containerMenu instanceof StorageContainerMenuBase<?> menu)) {
			return;
		}
		IStorageWrapper storage = menu.getStorageWrapper();
		MobCatcherUpgradeWrapper catcher = null;
		CapturedMob mob = null;
		for (MobCatcherUpgradeWrapper wrapper : storage.getUpgradeHandler().getWrappersThatImplement(MobCatcherUpgradeWrapper.class)) {
			for (CapturedMob captured : wrapper.getCapturedMobs()) {
				if (captured.id().equals(mobId)) {
					catcher = wrapper;
					mob = captured;
					break;
				}
			}
			if (mob != null) {
				break;
			}
		}
		if (catcher == null || mob == null) {
			return;
		}
		ServerLevel level = (ServerLevel) player.level();
		if (!releaseNearPlayer(level, player, mob)) {
			player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_release_failed"));
			return;
		}
		catcher.removeCaptured(mobId);
		refreshSlotAccess(player);
		player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_released"));
		playSound(player, SoundEvents.ITEM_PICKUP, 0.7F, 1.2F);
	}

	private static boolean releaseNearPlayer(ServerLevel level, ServerPlayer player, CapturedMob mob) {
		Vec3 look = player.getLookAngle();
		List<BlockPos> candidates = new ArrayList<>();
		Vec3 eye = player.getEyePosition();
		Vec3 end = eye.add(look.scale(4.0D));
		BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (hit.getType() != HitResult.Type.MISS) {
			candidates.add(hit.getBlockPos().relative(hit.getDirection()));
		}
		BlockPos front = BlockPos.containing(player.getX() + look.x * 2.0D, player.getY(), player.getZ() + look.z * 2.0D);
		candidates.add(front);
		candidates.add(front.above());
		candidates.add(player.blockPosition());
		candidates.add(player.blockPosition().above());
		for (BlockPos pos : candidates) {
			if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
				continue;
			}
			if (MobCatcherUpgradeWrapper.release(level, player, mob, Vec3.atBottomCenterOf(pos))) {
				return true;
			}
		}
		return false;
	}

	private static void refreshSlotAccess(Player player) {
		if (player instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof SlotAccessMenuInvoker invoker) {
			invoker.sophisticatedAdditions$sendAdditionalSlotInfo();
		}
	}

	private static void playSound(Player player, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
		player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, volume, pitch);
	}

	private static InteractionResult fail(ServerPlayer player, String key) {
		player.sendOverlayMessage(Component.translatable("gui.sophisticatedadditions.status.mob_catcher_" + key));
		playSound(player, SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F, 0.8F);
		return InteractionResult.FAIL;
	}
}
