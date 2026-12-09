package com.gontry.gestorage.client;

import com.gontry.gestorage.Gestorage;
import com.gontry.gestorage.network.ModNetworking;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class CarefulBreakKeybinds {
	private static final Path CONFIG_PATH = Path.of("config", "gestorage", "careful_break_keybinds.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final int CURRENT_VERSION = 1;

	public static String carefulBreakKey = "";
	public static String carefulDropKey = "";
	public static String alwaysCarefulKey = "";
	public static String treeCapitatorKey = "";
	public static String betterHarvestingKey = "";
	public static String autoReplantTreesKey = "";
	public static String autoReplantCropsKey = "";
	public static String enabledKey = "";

	private static boolean prevCarefulBreak = false;
	private static boolean prevCarefulDrop = false;
	private static boolean prevAlwaysCareful = false;
	private static boolean prevTreeCapitator = false;
	private static boolean prevBetterHarvesting = false;
	private static boolean prevAutoReplantTrees = false;
	private static boolean prevAutoReplantCrops = false;
	private static boolean prevEnabled = false;

	public static void register() {
		load();
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			long handle = client.getWindow() != null ? client.getWindow().getHandle() : 0;
			boolean baseActive = client.player != null
					&& handle != 0
					&& client.currentScreen == null
					&& !ReplayCompat.isPlaying();
			boolean moduleActive = baseActive && ClientCarefulBreakState.enabled;

			prevCarefulBreak = edge(carefulBreakKey, moduleActive, handle, prevCarefulBreak, 0);
			prevCarefulDrop = edge(carefulDropKey, moduleActive, handle, prevCarefulDrop, 1);
			prevAlwaysCareful = edge(alwaysCarefulKey, moduleActive, handle, prevAlwaysCareful, 2);
			prevTreeCapitator = edge(treeCapitatorKey, moduleActive, handle, prevTreeCapitator, 3);
			prevBetterHarvesting = edge(betterHarvestingKey, moduleActive, handle, prevBetterHarvesting, 4);
			prevAutoReplantTrees = edge(autoReplantTreesKey, moduleActive, handle, prevAutoReplantTrees, 5);
			prevAutoReplantCrops = edge(autoReplantCropsKey, moduleActive, handle, prevAutoReplantCrops, 6);
			prevEnabled = edge(enabledKey, baseActive, handle, prevEnabled, 7);
		});
	}

	private static boolean edge(String keybind, boolean active, long handle, boolean prev, int optionId) {
		boolean pressed = active && keybind != null && !keybind.isEmpty()
				&& KeybindHelper.isPressed(keybind, handle);
		if (pressed && !prev) {
			ClientPlayNetworking.send(new ModNetworking.ToggleCarefulBreakC2S(optionId));
		}
		return pressed;
	}

	public static void load() {
		try {
			if (Files.notExists(CONFIG_PATH)) {
				save();
				return;
			}
			backup();
			String content = Files.readString(CONFIG_PATH);
			if (content.isBlank()) { save(); return; }
			JsonObject json = GSON.fromJson(content, JsonObject.class);
			if (json == null) { save(); return; }
			int version = getInt(json, "version", CURRENT_VERSION);
			if (version != CURRENT_VERSION) {
				Gestorage.LOGGER.warn("Unknown careful_break keybind config version {} (expected {}), resetting to defaults",
						version, CURRENT_VERSION);
				resetToDefaults();
				save();
				return;
			}
			carefulBreakKey = getString(json, "carefulBreakKey");
			carefulDropKey = getString(json, "carefulDropKey");
			alwaysCarefulKey = getString(json, "alwaysCarefulKey");
			treeCapitatorKey = getString(json, "treeCapitatorKey");
			betterHarvestingKey = getString(json, "betterHarvestingKey");
			autoReplantTreesKey = getString(json, "autoReplantKey");
			autoReplantCropsKey = getString(json, "autoReplantCropsKey");
			enabledKey = getString(json, "enabledKey");
		} catch (Exception e) {
			Gestorage.LOGGER.error("Failed to load careful_break keybinds", e);
		}
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			JsonObject json = new JsonObject();
			json.addProperty("version", CURRENT_VERSION);
			json.addProperty("carefulBreakKey", carefulBreakKey);
			json.addProperty("carefulDropKey", carefulDropKey);
			json.addProperty("alwaysCarefulKey", alwaysCarefulKey);
			json.addProperty("treeCapitatorKey", treeCapitatorKey);
			json.addProperty("betterHarvestingKey", betterHarvestingKey);
			json.addProperty("autoReplantKey", autoReplantTreesKey);
			json.addProperty("autoReplantCropsKey", autoReplantCropsKey);
			json.addProperty("enabledKey", enabledKey);
			Files.writeString(CONFIG_PATH, GSON.toJson(json));
		} catch (IOException e) {
			Gestorage.LOGGER.error("Failed to save careful_break keybinds", e);
		}
	}

	private static void backup() {
		try {
			Path backup = CONFIG_PATH.resolveSibling(CONFIG_PATH.getFileName() + ".backup");
			Files.copy(CONFIG_PATH, backup, StandardCopyOption.REPLACE_EXISTING);
			Gestorage.LOGGER.debug("Created config backup: {}", backup.getFileName());
		} catch (IOException e) {
			Gestorage.LOGGER.warn("Failed to create config backup for {}", CONFIG_PATH, e);
		}
	}

	private static void resetToDefaults() {
		carefulBreakKey = "";
		carefulDropKey = "";
		alwaysCarefulKey = "";
		treeCapitatorKey = "";
		betterHarvestingKey = "";
		autoReplantTreesKey = "";
		autoReplantCropsKey = "";
		enabledKey = "";
	}

	private static String getString(JsonObject json, String key) {
		return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsString() : "";
	}

	private static int getInt(JsonObject json, String key, int fallback) {
		return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsInt() : fallback;
	}
}
