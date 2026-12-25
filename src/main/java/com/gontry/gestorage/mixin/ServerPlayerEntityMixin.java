package com.gontry.gestorage.mixin;

import com.gontry.gestorage.network.ShadowedSlotsSyncS2CPacket;
import com.gontry.gestorage.slotlock.SlotLockManager;
import com.gontry.gestorage.toolwheel.AutoToolManager;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public class ServerPlayerEntityMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void gestorage$onTick(CallbackInfo ci) {
		AutoToolManager.tick((ServerPlayerEntity) (Object) this);
	}

	/**
	 * Push a fresh shadow snapshot whenever a screen opens. Screen handlers send
	 * copies to the client, so the server must mirror the current state for the
	 * new sync id right away instead of waiting for a slot change.
	 */
	@Inject(method = "onScreenHandlerOpened", at = @At("TAIL"))
	private void gestorage$syncShadowedSlotsOnScreenOpen(ScreenHandler handler, CallbackInfo ci) {
		ShadowedSlotsSyncS2CPacket.syncNow(handler, handler.syncId, (ServerPlayerEntity) (Object) this);
	}

	/**
	 * The inventory screen is opened client-side with the player handler's sync id
	 * (0), so closing a container must refresh that handler's snapshot; otherwise
	 * any cached unchanged state would leave the client mirroring the closed menu.
	 */
	@Inject(method = "onHandledScreenClosed", at = @At("TAIL"))
	private void gestorage$syncShadowedSlotsOnScreenClose(CallbackInfo ci) {
		ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
		ScreenHandler playerHandler = player.currentScreenHandler;
		ShadowedSlotsSyncS2CPacket.syncNow(playerHandler, playerHandler.syncId, player);
	}

	/**
	 * Q outside any screen calls this directly (the THROW slot action is covered by
	 * {@link ScreenHandlerMixin}). Cancel and re-sync the open handler afterwards so
	 * the client does not keep a predicted copy of the dropped item. The method is
	 * {@code void} on 1.21.11, so cancelling it has no return value to restore.
	 */
	@Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
	private void gestorage$preventLockedDrop(boolean entireStack, CallbackInfo ci) {
		ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
		if (!SlotLockManager.shouldPreventDrop(player)) return;

		ci.cancel();
		MinecraftServer server = player.getEntityWorld().getServer();
		if (server != null) {
			server.execute(() -> player.currentScreenHandler.updateToClient());
		}
	}
}
