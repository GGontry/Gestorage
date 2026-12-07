package com.gontry.gestorage.mixin;

import com.gontry.gestorage.shulker.LithiumHopperCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tracks Lithium's hopper stack lists so their cached {@code fullSlots} count can
 * be recomputed when the single shulker stacking rule changes.
 *
 * <p>Lithium only recomputes that count when an inventory changes. Changing
 * {@code gestorage:stackable_shulkers} changes the effective max count without
 * touching any inventory, so a cache filled under the old rule can leave a hopper
 * stuck until something else mutates the destination. Registering each list lets
 * {@link LithiumHopperCache} invalidate it on a rule change. Lithium is optional,
 * so the target is marked {@link Pseudo} and the injection is not required.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.lithium.common.hopper.LithiumStackList")
public class LithiumStackListMixin {
	@Inject(method = "<init>", at = @At("RETURN"), require = 0)
	private void gestorage$register(CallbackInfo ci) {
		LithiumHopperCache.register((Object) this);
	}
}
