package com.huziyang.sophisticatedadditions.mobcatcher;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record MobCatcherCapturePayload(int entityId, int targetEntityId, int durationTicks) {
	public static final ResourceLocation CHANNEL = SophisticatedAdditions.id("capture_mob_animation");

	public static void register() {
	}

	public static void send(ServerPlayer player, int entityId, int targetEntityId, int durationTicks) {
		FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
		buf.writeVarInt(entityId);
		buf.writeVarInt(targetEntityId);
		buf.writeVarInt(durationTicks);
		ServerPlayNetworking.send(player, CHANNEL, buf);
	}
}
