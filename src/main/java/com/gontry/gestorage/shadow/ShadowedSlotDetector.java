package com.gontry.gestorage.shadow;

import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Detects the reference aliasing used by AntiShadowPatch: one {@link ItemStack}
 * instance visible in more than one slot, or in a slot and on the cursor.
 * Also marks instances in {@link ShadowRegistry} so a lone visible copy remains
 * recognizable after the other copy is hidden in a closed container.
 */
public final class ShadowedSlotDetector {
	private ShadowedSlotDetector() {}

	public static Result detect(ScreenHandler handler) {
		List<Integer> shadowed = new ArrayList<>();
		boolean cursorShadowed = false;
		ItemStack cursor = handler.getCursorStack();

		// IdentityHashMap is essential: equal-but-distinct stacks are not shadowed.
		Map<ItemStack, Integer> firstSlot = new IdentityHashMap<>();
		for (Slot slot : handler.slots) {
			ItemStack stack = slot.getStack();
			if (stack == null || stack.isEmpty()) continue;

			if (ShadowRegistry.isMarked(stack)) {
				shadowed.add(slot.getIndex());
			}

			Integer previous = firstSlot.get(stack);
			if (previous == null) {
				firstSlot.put(stack, slot.getIndex());
			} else {
				ShadowRegistry.mark(stack);
				if (!shadowed.contains(previous)) shadowed.add(previous);
				if (!shadowed.contains(slot.getIndex())) shadowed.add(slot.getIndex());
			}
		}

		if (cursor != null && !cursor.isEmpty()) {
			if (ShadowRegistry.isMarked(cursor)) cursorShadowed = true;
			Integer slotIndex = firstSlot.get(cursor);
			if (slotIndex != null) {
				ShadowRegistry.mark(cursor);
				cursorShadowed = true;
				if (!shadowed.contains(slotIndex)) shadowed.add(slotIndex);
			}
		}

		shadowed.sort(Integer::compareTo);
		return new Result(List.copyOf(shadowed), cursorShadowed);
	}

	public record Result(List<Integer> slots, boolean cursorShadowed) {}
}
