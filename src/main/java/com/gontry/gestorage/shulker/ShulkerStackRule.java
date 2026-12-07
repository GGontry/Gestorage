package com.gontry.gestorage.shulker;

import com.gontry.gestorage.ModGameRules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.rule.GameRules;

/**
 * Resolves the {@code gestorage:stackable_shulkers} game rule for call sites that have no
 * world at hand, such as {@code ItemStack.getMaxCount()}.
 *
 * <p>Game rules are per-world since 1.21.11, but Gestorage keeps its 1.21.1
 * server-wide meaning by always resolving the overworld's {@link GameRules}; commands
 * and the mirror packets use the same overworld rules. Rule objects mutate in place,
 * so the reference always returns the current value, including after a vanilla
 * {@code /gamerule} change, with no cache to invalidate.
 *
 * <p>A client has no server instance and Minecraft does not sync game rules to it,
 * so the client reads the mirror the server pushes with the {@code shulker_stack_state}
 * packet instead.
 */
public final class ShulkerStackRule {
	private static volatile GameRules serverRules;
	private static volatile boolean clientMirror;

	private ShulkerStackRule() {}

	public static void onServerStarted(MinecraftServer server) {
		serverRules = ModGameRules.getGlobalRules(server);
	}

	public static void onServerStopped() {
		serverRules = null;
	}

	public static boolean enabled() {
		GameRules rules = serverRules;
		if (rules != null) {
			return ModGameRules.isStackableShulkers(rules);
		}
		return clientMirror;
	}

	public static void setClientMirror(boolean enabled) {
		clientMirror = enabled;
	}

	/** Drops the mirrored state when leaving a world. */
	public static void resetClientMirror() {
		clientMirror = false;
	}
}
