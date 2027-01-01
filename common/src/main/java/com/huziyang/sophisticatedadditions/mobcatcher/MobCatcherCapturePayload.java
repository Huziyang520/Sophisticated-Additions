package com.huziyang.sophisticatedadditions.mobcatcher;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record MobCatcherCapturePayload(int entityId, int targetEntityId, int durationTicks) implements CustomPacketPayload {
	public static final Type<MobCatcherCapturePayload> TYPE = new Type<>(SophisticatedAdditions.id("capture_mob_animation"));
	public static final StreamCodec<RegistryFriendlyByteBuf, MobCatcherCapturePayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, MobCatcherCapturePayload::entityId,
			ByteBufCodecs.VAR_INT, MobCatcherCapturePayload::targetEntityId,
			ByteBufCodecs.VAR_INT, MobCatcherCapturePayload::durationTicks,
			MobCatcherCapturePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void register() {
		PayloadTypeRegistry.clientboundPlay().register(TYPE, STREAM_CODEC);
	}

	public static void send(ServerPlayer player, int entityId, int targetEntityId, int durationTicks) {
		ServerPlayNetworking.send(player, new MobCatcherCapturePayload(entityId, targetEntityId, durationTicks));
	}
}
