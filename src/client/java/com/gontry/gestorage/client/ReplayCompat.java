package com.gontry.gestorage.client;

import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Method;

/**
 * Soft detection of replay playback. A replay mod's playback server is a normal
 * integrated server, so it accepts Gestorage's C2S packets; reacting to live input
 * while a recording plays would open Gestorage menus inside the replay. Flashback is
 * optional, so the check is resolved reflectively once and every failure is treated
 * as "not playing" to leave normal gameplay untouched.
 */
public final class ReplayCompat {
	private static final String FLASHBACK_MOD_ID = "flashback";
	private static final String FLASHBACK_CLASS = "com.moulberry.flashback.Flashback";

	private static Method isInReplay;
	private static boolean resolved;

	private ReplayCompat() {}

	/** True while a recorded replay is playing back (including the opening phase). */
	public static boolean isPlaying() {
		if (!FabricLoader.getInstance().isModLoaded(FLASHBACK_MOD_ID)) return false;
		Method method = isInReplayMethod();
		if (method == null) return false;
		try {
			return Boolean.TRUE.equals(method.invoke(null));
		} catch (ReflectiveOperationException | RuntimeException e) {
			return false;
		}
	}

	private static Method isInReplayMethod() {
		if (resolved) return isInReplay;
		resolved = true;
		try {
			isInReplay = Class.forName(FLASHBACK_CLASS).getMethod("isInReplay");
		} catch (ReflectiveOperationException | LinkageError e) {
			isInReplay = null;
		}
		return isInReplay;
	}
}
