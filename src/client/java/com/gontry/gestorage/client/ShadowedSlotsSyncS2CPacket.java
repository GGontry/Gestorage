package com.gontry.gestorage.client;

import com.gontry.gestorage.network.ModNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Applies the server's shadowed-slot snapshot to the matching screen handler. */
public class ShadowedSlotsSyncS2CPacket {
	public static void handle(ModNetworking.ShadowedSlotsSyncS2C payload, ClientPlayNetworking.Context context) {
		context.client().execute(() -> ClientShadowState.apply(payload.syncId(), payload.slots(), payload.cursorShadowed()));
	}
}
