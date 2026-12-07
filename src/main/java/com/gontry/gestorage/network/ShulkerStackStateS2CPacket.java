package com.gontry.gestorage.network;

import com.gontry.gestorage.ModGameRules;
import com.gontry.gestorage.shulker.LithiumHopperCache;
import com.gontry.gestorage.shulker.ShulkerStackNormalizer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.rule.GameRules;

public final class ShulkerStackStateS2CPacket {
	private static boolean lastBroadcast;

	private ShulkerStackStateS2CPacket() {}

	public static void sendTo(ServerPlayerEntity player) {
		ServerPlayNetworking.send(player, buildState(player.getEntityWorld().getServer()));
	}

	public static void broadcast(MinecraftServer server) {
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			ServerPlayNetworking.send(player, buildState(server));
		}
	}

	/**
	 * Pushes the single stacking rule to every client whenever it changes, so a
	 * plain vanilla {@code /gamerule} is mirrored just like the
	 * {@code /gestorage shulkerstack} command. A change can make Lithium's cached
	 * full-slot counts stale, and turning stacking off also has to split stacks
	 * that no longer fit.
	 */
	public static void syncIfChanged(MinecraftServer server) {
		boolean enabled = ModGameRules.isStackableShulkers(ModGameRules.getGlobalRules(server));
		if (enabled == lastBroadcast) return;

		boolean turnedOff = lastBroadcast && !enabled;
		lastBroadcast = enabled;

		LithiumHopperCache.invalidateAll();
		if (turnedOff) {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				ShulkerStackNormalizer.normalize(player);
			}
		}
		broadcast(server);
	}

	public static void reset() {
		lastBroadcast = false;
	}

	private static ModNetworking.ShulkerStackStateS2C buildState(MinecraftServer server) {
		GameRules rules = ModGameRules.getGlobalRules(server);
		return new ModNetworking.ShulkerStackStateS2C(
				ModGameRules.isStackableShulkers(rules),
				false
		);
	}
}
