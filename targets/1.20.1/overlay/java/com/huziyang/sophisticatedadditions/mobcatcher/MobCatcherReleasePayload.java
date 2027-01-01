package com.huziyang.sophisticatedadditions.mobcatcher;

import com.huziyang.sophisticatedadditions.SophisticatedAdditions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record MobCatcherReleasePayload(UUID mobId) {
	public static final ResourceLocation CHANNEL = SophisticatedAdditions.id("release_mob");

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(CHANNEL, (server, player, handler, buf, responseSender) -> {
			UUID mobId = buf.readUUID();
			server.execute(() -> MobCatcherHelper.releaseFromMenu(player, mobId));
		});
	}
}
