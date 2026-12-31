package com.huziyang.sophisticatedadditions.mobcatcher;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record MobCatcherReleasePayload(UUID mobId) implements CustomPacketPayload {
	public static final Type<MobCatcherReleasePayload> TYPE = new Type<>(SophisticatedAdditions.id("release_mob"));
	public static final StreamCodec<RegistryFriendlyByteBuf, MobCatcherReleasePayload> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, MobCatcherReleasePayload::mobId, MobCatcherReleasePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(TYPE, STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
				MobCatcherHelper.releaseFromMenu(context.player(), payload.mobId()));
	}
}
