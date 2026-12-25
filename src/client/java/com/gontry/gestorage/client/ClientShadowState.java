package com.gontry.gestorage.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Client mirror of the shadowed slots reported for each screen handler sync id.
 * Kept per sync id so an update for a closing screen never clobbers the state
 * of the player inventory screen (which opens client-side with sync id 0).
 */
public final class ClientShadowState {
	private static final Map<Integer, Snapshot> STATES = new HashMap<>();

	private ClientShadowState() {}

	public static void apply(int syncId, List<Integer> slots, boolean cursorShadowed) {
		STATES.put(syncId, new Snapshot(new HashSet<>(slots), cursorShadowed));
	}

	public static boolean isSlotShadowed(int syncId, int index) {
		Snapshot snapshot = STATES.get(syncId);
		return snapshot != null && snapshot.slots.contains(index);
	}

	public static boolean isCursorShadowed(int syncId) {
		Snapshot snapshot = STATES.get(syncId);
		return snapshot != null && snapshot.cursorShadowed;
	}

	public static void clear() {
		STATES.clear();
	}

	private record Snapshot(Set<Integer> slots, boolean cursorShadowed) {}
}
