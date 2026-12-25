package com.gontry.gestorage.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;

/**
 * Draws all module slot outlines as nested 1px borders so they stay visible
 * together without overlapping. Priority (outermost to innermost) is
 * Slot Lock -> Shulker Restock -> Shadowing Helper; each lower-priority border
 * sits directly against the previous one with no gap.
 */
public final class SlotOutlineRenderer {
	private static final int SLOT_SIZE = 16;

	private SlotOutlineRenderer() {}

	public static void renderSlotBorder(DrawContext context, Slot slot, HandledScreen<?> screen) {
		int[] colors = {
				SlotLockRenderer.getBorderColor(slot, screen),
				ShulkerRefillRenderer.getBorderColor(slot, screen),
				ShadowingHelperRenderer.getBorderColor(slot, screen)
		};

		int inset = 0;
		for (int color : colors) {
			if (color == 0) continue;
			drawOutline(context, slot.x + inset, slot.y + inset, SLOT_SIZE - inset * 2, color);
			inset++;
		}
	}

	private static void drawOutline(DrawContext context, int x, int y, int size, int color) {
		context.fill(x, y, x + size, y + 1, color);
		context.fill(x, y + size - 1, x + size, y + size, color);
		context.fill(x, y + 1, x + 1, y + size - 1, color);
		context.fill(x + size - 1, y + 1, x + size, y + size - 1, color);
	}
}
