package com.gontry.gestorage.client;

import com.gontry.gestorage.client.config.ModuleConfig;
import com.gontry.gestorage.mixin.ScreenHandlerAccessor;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

/**
 * Highlights shadowed item stacks (the same ItemStack instance shared by multiple slots),
 * the form produced by AntiShadowPatch's item-shadowing feature.
 */
public final class ShadowingHelperRenderer {
	private static final int OUTLINE_COLOR = 0xCC00FFFF;

	private ShadowingHelperRenderer() {}

	/** Returns the outline color for this slot, or 0 when no outline applies. */
	public static int getBorderColor(Slot slot, HandledScreen<?> screen) {
		if (!ModuleConfig.shadowingHelper().enabled()) return 0;
		if (!ModuleConfig.shadowingHelper().showOutline()) return 0;
		if (!isShadowedSlot(slot, screen)) return 0;
		return OUTLINE_COLOR;
	}

	/** True when this slot is server-marked as shadowed or shares its stack instance with another location. */
	public static boolean isShadowedSlot(Slot slot, HandledScreen<?> screen) {
		ItemStack stack = slot.getStack();
		if (stack == null || stack.isEmpty() || screen == null || screen.getScreenHandler() == null) return false;

		ScreenHandler handler = screen.getScreenHandler();
		int syncId = ((ScreenHandlerAccessor) handler).gestorage_getSyncId();
		if (ClientShadowState.isSlotShadowed(syncId, slot.getIndex())) return true;
		if (handler.getCursorStack() == stack) return true;
		for (Slot other : handler.slots) {
			if (other == slot) continue;
			if (other.getStack() == stack) return true;
		}
		return false;
	}

	/** True when this stack is server-marked as shadowed or shares its instance with another visible location. */
	public static boolean isShadowedStack(ItemStack stack, HandledScreen<?> screen) {
		if (stack == null || stack.isEmpty() || screen == null || screen.getScreenHandler() == null) return false;

		ScreenHandler handler = screen.getScreenHandler();
		int syncId = ((ScreenHandlerAccessor) handler).gestorage_getSyncId();
		// The client receives copies of synced stacks, so slot indices come from the server.
		int matches = 0;
		if (handler.getCursorStack() == stack) {
			matches++;
			if (ClientShadowState.isCursorShadowed(syncId)) return true;
		}
		for (Slot slot : handler.slots) {
			if (slot.getStack() == stack) {
				matches++;
				if (ClientShadowState.isSlotShadowed(syncId, slot.getIndex())) return true;
				if (matches >= 2) return true;
			}
		}
		return false;
	}
}
