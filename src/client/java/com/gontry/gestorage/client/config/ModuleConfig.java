package com.gontry.gestorage.client.config;

import com.gontry.gestorage.Gestorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Gateway to the per-module client configs (owo configs).
 *
 * The owo wrappers (EnderChestConfig, etc.) are generated at compile time from
 * the {@code *ConfigModel} classes in this package. {@link #initialize()} must
 * run before any module code reads a config.
 */
public final class ModuleConfig {
	private static EnderChestConfig ENDER_CHEST;
	private static ShulkerRefillConfig SHULKER_REFILL;
	private static StorageOverlayConfig STORAGE_OVERLAY;
	private static InventorySortingConfig INVENTORY_SORTING;
	private static ToolWheelConfig TOOL_WHEEL;
	private static SlotLockConfig SLOT_LOCK;
	private static InspectorConfig INSPECTOR;
	private static ShadowingHelperConfig SHADOWING_HELPER;

	private ModuleConfig() {}

	public static void initialize() {
		// Back up each config once, then bootstrap every module config.
		createBackup(Path.of("config", "gestorage", "ender_chest.json5"));
		createBackup(Path.of("config", "gestorage", "shulker_refill.json5"));
		createBackup(Path.of("config", "gestorage", "storage_overlay.json5"));
		createBackup(Path.of("config", "gestorage", "inventory_sorting.json5"));
		createBackup(Path.of("config", "gestorage", "tool_wheel.json5"));
		createBackup(Path.of("config", "gestorage", "slot_lock.json5"));
		createBackup(Path.of("config", "gestorage", "inspector.json5"));
		createBackup(Path.of("config", "gestorage", "shadowing_helper.json5"));
		// Migrate old config name from Better Item Shadowing (dev rename).
		migrateConfig(Path.of("config", "gestorage", "better_item_shadowing.json5"),
				Path.of("config", "gestorage", "shadowing_helper.json5"));
		ENDER_CHEST = EnderChestConfig.createAndLoad();
		SHULKER_REFILL = ShulkerRefillConfig.createAndLoad();
		STORAGE_OVERLAY = StorageOverlayConfig.createAndLoad();
		INVENTORY_SORTING = InventorySortingConfig.createAndLoad();
		TOOL_WHEEL = ToolWheelConfig.createAndLoad();
		SLOT_LOCK = SlotLockConfig.createAndLoad();
		INSPECTOR = InspectorConfig.createAndLoad();
		SHADOWING_HELPER = ShadowingHelperConfig.createAndLoad();
		Gestorage.LOGGER.info("Module configs initialized");
	}

	public static EnderChestConfig enderChest() {
		return ENDER_CHEST;
	}

	public static ShulkerRefillConfig shulkerRefill() {
		return SHULKER_REFILL;
	}

	public static StorageOverlayConfig storageOverlay() {
		return STORAGE_OVERLAY;
	}

	public static InventorySortingConfig inventorySorting() {
		return INVENTORY_SORTING;
	}

	public static ToolWheelConfig toolWheel() {
		return TOOL_WHEEL;
	}

	public static SlotLockConfig slotLock() {
		return SLOT_LOCK;
	}

	public static InspectorConfig inspector() {
		return INSPECTOR;
	}

	public static ShadowingHelperConfig shadowingHelper() {
		return SHADOWING_HELPER;
	}

	static void createBackup(Path configPath) {
		try {
			if (Files.exists(configPath)) {
				Path backup = configPath.getParent().resolve(configPath.getFileName() + ".backup");
				Files.copy(configPath, backup, StandardCopyOption.REPLACE_EXISTING);
				Gestorage.LOGGER.debug("Created config backup: {}", backup.getFileName());
			}
		} catch (IOException e) {
			Gestorage.LOGGER.warn("Failed to create config backup for {}", configPath, e);
		}
	}

	private static void migrateConfig(Path from, Path to) {
		try {
			if (Files.exists(from) && !Files.exists(to)) {
				Files.copy(from, to);
				Gestorage.LOGGER.info("Migrated config {} -> {}", from.getFileName(), to.getFileName());
			}
		} catch (IOException e) {
			Gestorage.LOGGER.warn("Failed to migrate config {} -> {}", from, to, e);
		}
	}
}
