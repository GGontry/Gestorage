package com.gontry.gestorage;

import com.gontry.gestorage.command.GestorageCommands;
import com.gontry.gestorage.config.CarefulBreakServerConfig;
import com.gontry.gestorage.inventory.EnderOverflowState;
import com.gontry.gestorage.network.CarefulBreakStateS2CPacket;
import com.gontry.gestorage.network.EnderSizeChangedS2CPacket;
import com.gontry.gestorage.network.ModNetworking;
import com.gontry.gestorage.network.ShulkerStackStateS2CPacket;
import com.gontry.gestorage.network.SlotLockSyncS2CPacket;
import com.gontry.gestorage.network.ToolWheelEnchPrefS2CPacket;
import com.gontry.gestorage.network.ToolWheelSyncS2CPacket;
import com.gontry.gestorage.shadow.ShadowRegistry;
import com.gontry.gestorage.shulker.ShulkerStackMigration;
import com.gontry.gestorage.shulker.ShulkerStackNormalizer;
import com.gontry.gestorage.shulker.ShulkerStackRule;
import com.gontry.gestorage.slotlock.SlotLockManager;
import com.gontry.gestorage.slotlock.SlotLockState;
import com.gontry.gestorage.toolwheel.AutoToolManager;
import com.gontry.gestorage.toolwheel.ToolWheelState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric mod entry point (common side).
 *
 * New modules (e.g. a new inventory module) are wired from here on the common
 * side and from {@code GestorageClient} on the physical client side. Module
 * registration blocks are grouped so a module can be added or removed cleanly.
 */
public class Gestorage implements ModInitializer {
	public static final String MOD_ID = "gestorage";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// 1. Game rules and menus first, so everything below can reference them.
		ModGameRules.register();
		ModMenus.register();
		// 2. Networking must be registered before any packet can arrive.
		ModNetworking.register();
		GestorageCommands.register();
		// 3. Server-side configs loaded before their first read.
		CarefulBreakServerConfig.load();

		// Push each player's own Careful Break state on join, so the client always
		// shows the server-authoritative configuration for that player.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			CarefulBreakServerConfig.remember(handler.player);
			CarefulBreakStateS2CPacket.sendTo(handler.player);
			// A world whose rule is already off may still hold legacy over-max
			// stacks from before the rule changed; split them before syncing.
			ShulkerStackNormalizer.normalize(handler.player);
			ShulkerStackStateS2CPacket.sendTo(handler.player);
			EnderSizeChangedS2CPacket.sendTo(handler.player);
			ToolWheelSyncS2CPacket.sendTo(handler.player);
			ToolWheelEnchPrefS2CPacket.sendTo(handler.player);
			SlotLockSyncS2CPacket.sendTo(handler.player);
		});

		// Stackable Shulkers lives in a game rule: grab the live rules object once the
		// world is loaded, import any legacy config, and mirror later rule changes
		// (including a plain /gamerule) to the clients.
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ShulkerStackRule.onServerStarted(server);
			// Import the values saved under the pre-1.21.11 rule names, then the
			// retired config flag (which can only turn stacking on).
			GameRuleNameMigration.apply(server);
			ShulkerStackMigration.run(server);
		});

		ServerTickEvents.END_SERVER_TICK.register(ShulkerStackStateS2CPacket::syncIfChanged);
		ServerTickEvents.END_SERVER_TICK.register(EnderSizeChangedS2CPacket::syncIfChanged);

		// Tool Wheel state caches are per-UUID; drop them when the player leaves
		// and when the (integrated) server shuts down so no stale instance lingers.
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ToolWheelState.clearCache(handler.player.getUuid());
			AutoToolManager.clear(handler.player.getUuid());
			SlotLockState.clearCache(handler.player.getUuid());
			SlotLockManager.clear(handler.player.getUuid());
		});

		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			ToolWheelState.clearCacheAll();
			AutoToolManager.clearAll();
			SlotLockState.clearCacheAll();
			SlotLockManager.clearAll();
			EnderOverflowState.resetSessionBackups();
			ShadowRegistry.clear();
			ShulkerStackRule.onServerStopped();
			ShulkerStackStateS2CPacket.reset();
			EnderSizeChangedS2CPacket.reset();
		});

		LOGGER.info("Gestorage initialized!");
	}
}
