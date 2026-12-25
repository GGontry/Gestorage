package com.gontry.gestorage.mixin;

import com.gontry.gestorage.network.ShadowedSlotsSyncS2CPacket;
import com.gontry.gestorage.slotlock.SlotLockManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Prevents Q / drag-out drops on locked slots, and mirrors AntiShadowPatch's
 * reference aliasing to the client for the Shadowing Helper indicators.
 */
@Mixin(ScreenHandler.class)
public class ScreenHandlerMixin {
	@Shadow @Final private List<ScreenHandlerListener> listeners;
	@Shadow private int syncId;

	@Inject(method = "onSlotClick", at = @At("HEAD"), cancellable = true)
	private void gestorage$preventLockedThrow(int slotIndex, int button, SlotActionType actionType,
			PlayerEntity player, CallbackInfo ci) {
		if (actionType != SlotActionType.THROW) return;
		if (!(player instanceof ServerPlayerEntity serverPlayer)) return;

		ScreenHandler self = (ScreenHandler) (Object) this;
		if (self != serverPlayer.currentScreenHandler) return;
		if (slotIndex < 0 || slotIndex >= self.slots.size()) return;

		Slot slot = self.slots.get(slotIndex);
		if (!SlotLockManager.shouldPreventDrop(serverPlayer, slot)) return;

		ci.cancel();
		MinecraftServer server = serverPlayer.getEntityWorld().getServer();
		if (server != null) {
			server.execute(() -> serverPlayer.currentScreenHandler.updateToClient());
		}
	}

	@Inject(method = "onSlotClick", at = @At("TAIL"))
	private void gestorage$syncShadowedSlotsAfterClick(int slotIndex, int button, SlotActionType actionType,
			PlayerEntity player, CallbackInfo ci) {
		gestorage$syncShadowedSlotsToPlayer(player);
	}

	// AntiShadowPatch applies item shadowing inside internalOnSlotClick (1.21.11).
	@Inject(method = "internalOnSlotClick", at = @At("TAIL"))
	private void gestorage$syncShadowedSlotsAfterInternalClick(int slotIndex, int button, SlotActionType actionType,
			PlayerEntity player, CallbackInfo ci) {
		gestorage$syncShadowedSlotsToPlayer(player);
	}

	private void gestorage$syncShadowedSlotsToPlayer(PlayerEntity player) {
		if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
		ScreenHandler self = (ScreenHandler) (Object) this;
		ShadowedSlotsSyncS2CPacket.syncForPlayer(self, this.syncId, serverPlayer);
		// Re-send next tick in case another mixin mutates the handler after this TAIL.
		MinecraftServer server = serverPlayer.getEntityWorld().getServer();
		if (server != null) {
			server.execute(() -> {
				if (serverPlayer.currentScreenHandler == self) {
					ShadowedSlotsSyncS2CPacket.syncForPlayer(self, this.syncId, serverPlayer);
				}
			});
		}
	}

	@Inject(method = "sendContentUpdates", at = @At("TAIL"))
	private void gestorage$syncShadowedSlots(CallbackInfo ci) {
		gestorage$syncShadowedSlots();
	}

	@Inject(method = "syncState", at = @At("TAIL"))
	private void gestorage$syncShadowedSlotsOnState(CallbackInfo ci) {
		gestorage$syncShadowedSlots();
	}

	@Inject(method = "onClosed", at = @At("HEAD"))
	private void gestorage$forgetShadowedSlots(PlayerEntity player, CallbackInfo ci) {
		ShadowedSlotsSyncS2CPacket.forget((ScreenHandler) (Object) this);
	}

	private void gestorage$syncShadowedSlots() {
		ShadowedSlotsSyncS2CPacket.syncIfChanged((ScreenHandler) (Object) this, this.syncId, this.listeners);
	}
}
