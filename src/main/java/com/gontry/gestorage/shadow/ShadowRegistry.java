package com.gontry.gestorage.shadow;

import net.minecraft.item.ItemStack;

import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Remembers ItemStack instances that were observed as shadowed (shared by
 * reference). This lets the indicator show up even when only one copy is
 * currently visible in the open screen handler.
 */
public final class ShadowRegistry {
	private static final ReferenceQueue<ItemStack> QUEUE = new ReferenceQueue<>();
	private static final Set<WeakIdentityRef> SHADOWED = Collections.synchronizedSet(new HashSet<>());

	private ShadowRegistry() {}

	public static void mark(ItemStack stack) {
		if (stack == null || stack.isEmpty()) return;
		clean();
		SHADOWED.add(new WeakIdentityRef(stack, QUEUE));
	}

	public static boolean isMarked(ItemStack stack) {
		if (stack == null || stack.isEmpty()) return false;
		clean();
		return SHADOWED.contains(new WeakIdentityRef(stack, null));
	}

	public static void clear() {
		SHADOWED.clear();
		while (QUEUE.poll() != null) {
			// drain
		}
	}

	private static void clean() {
		Reference<? extends ItemStack> ref;
		while ((ref = QUEUE.poll()) != null) {
			SHADOWED.remove(ref);
		}
	}

	private static final class WeakIdentityRef extends WeakReference<ItemStack> {
		private final int identityHash;

		private WeakIdentityRef(ItemStack referent, ReferenceQueue<ItemStack> queue) {
			super(referent, queue);
			this.identityHash = System.identityHashCode(referent);
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof WeakIdentityRef other)) return false;
			ItemStack a = this.get();
			ItemStack b = other.get();
			return a != null && a == b;
		}

		@Override
		public int hashCode() {
			return identityHash;
		}
	}
}
