package com.gontry.gestorage.network;

import com.gontry.gestorage.shadow.ShadowedSlotDetector;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Mirrors server-detected shadowed slots to the owning player. The state is
 * cached per handler so idle screens do not receive a packet every tick.
 */
public final class ShadowedSlotsSyncS2CPacket {
	private static final Map<ScreenHandler, ModNetworking.ShadowedSlotsSyncS2C> LAST_STATES = new WeakHashMap<>();

	private ShadowedSlotsSyncS2CPacket() {}

	public static void syncIfChanged(ScreenHandler handler, int syncId, List<ScreenHandlerListener> listeners) {
		ServerPlayerEntity target = resolvePlayer(handler, listeners);
		if (target == null) return;
		syncForPlayer(handler, syncId, target, false);
	}

	/** Sends the current shadow state to a known player (used by slot-click hook). */
	public static void syncForPlayer(ScreenHandler handler, int syncId, ServerPlayerEntity player) {
		syncForPlayer(handler, syncId, player, true);
	}

	/** Force-sends the current shadow state when a screen opens or closes. */
	public static void syncNow(ScreenHandler handler, int syncId, ServerPlayerEntity player) {
		syncForPlayer(handler, syncId, player, true);
	}

	private static void syncForPlayer(ScreenHandler handler, int syncId, ServerPlayerEntity player, boolean force) {
		ShadowedSlotDetector.Result result = ShadowedSlotDetector.detect(handler);
		ModNetworking.ShadowedSlotsSyncS2C payload =
				new ModNetworking.ShadowedSlotsSyncS2C(syncId, result.slots(), result.cursorShadowed());
		ModNetworking.ShadowedSlotsSyncS2C previous = LAST_STATES.put(handler, payload);
		if (!force && payload.equals(previous)) return;
		ServerPlayNetworking.send(player, payload);
	}

	public static void forget(ScreenHandler handler) {
		LAST_STATES.remove(handler);
	}

	private static ServerPlayerEntity resolvePlayer(ScreenHandler handler, List<ScreenHandlerListener> listeners) {
		for (ScreenHandlerListener listener : listeners) {
			if (listener instanceof ServerPlayerEntity player) return player;
		}
		// 1.21.11 screen handler listeners may not be the player entity; resolve via owned inventory.
		for (Slot slot : handler.slots) {
			if (slot.inventory instanceof PlayerInventory inv && inv.player instanceof ServerPlayerEntity player) {
				return player;
			}
		}
		return null;
	}
}
