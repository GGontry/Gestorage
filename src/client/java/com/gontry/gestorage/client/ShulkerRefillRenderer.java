package com.gontry.gestorage.client;

import com.gontry.gestorage.client.config.ModuleConfig;
import com.gontry.gestorage.refill.ShulkerLink;
import com.gontry.gestorage.refill.ShulkerLinkManager;
import com.gontry.gestorage.screen.InventoryTypeProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;

import java.util.List;

public class ShulkerRefillRenderer {
	private static final int LINKED_BORDER_COLOR = 0xCC9932CC;
	private static final int MARKED_BORDER_COLOR = 0xCC00FF00;

	/** Returns the outline color for this slot, or 0 when no outline applies. */
	public static int getBorderColor(Slot slot, HandledScreen<?> screen) {
		if (!ModuleConfig.shulkerRefill().enabled()) return 0;
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null) return 0;

		String worldKey = WorldKeyHelper.getFullWorldKey(client);
		if (worldKey == null) return 0;
		String slotType = getSlotType(slot, screen);
		if (slotType == null) return 0;

		int marked = ShulkerRefillKeybinds.getMarkedSlot();
		String markedType = ShulkerRefillKeybinds.getMarkedSlotType();
		if (marked >= 0 && slot.getIndex() == marked && markedType.equals(slotType)) {
			return MARKED_BORDER_COLOR;
		}

		List<ShulkerLink> links = ShulkerLinkManager.getLinksForWorld(worldKey);
		for (ShulkerLink link : links) {
			if ((slot.getIndex() == link.sourceSlot() && slotType.equals(link.sourceType())) ||
				(slot.getIndex() == link.targetSlot() && slotType.equals(link.targetType()))) {
				return LINKED_BORDER_COLOR;
			}
		}
		return 0;
	}

	static String getSlotType(Slot slot, HandledScreen<?> screen) {
		if (slot.inventory instanceof net.minecraft.entity.player.PlayerInventory) return "player";
		if (slot.inventory instanceof net.minecraft.inventory.EnderChestInventory) return "ender_normal";

		if (screen instanceof InventoryTypeProvider provider) {
			return provider.getInventoryType();
		}

		return null;
	}
}
