package com.gontry.gestorage.network;

import com.gontry.gestorage.Gestorage;
import com.gontry.gestorage.toolwheel.ToolWheelState;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/**
 * Central packet registry.
 *
 * Every payload lives here as a {@link CustomPayload} record. Adding a new packet
 * touches exactly four places: its packet ID, its codec, the registration call in
 * {@link #register()}, and the record itself. The codec IS the wire format and
 * must never change for an existing packet once a release goes out.
 */
public class ModNetworking {
	public static final CustomPayload.Id<OpenEnderChestC2S> OPEN_ENDER_CHEST =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "open_ender_chest"));

	public static final CustomPayload.Id<OpenEnderScreenS2C> OPEN_ENDER_SCREEN =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "open_ender_screen"));

	public static final CustomPayload.Id<EnderSizeChangedS2C> ENDER_SIZE_CHANGED =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "ender_size_changed"));

	public static final CustomPayload.Id<RefillRequestC2S> REFILL_REQUEST =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "refill_request"));

	public static final CustomPayload.Id<SortInventoryC2S> SORT_INVENTORY =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "sort_inventory"));

	public static final CustomPayload.Id<OpenConfigScreenS2C> OPEN_CONFIG_SCREEN =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "open_config_screen"));

	public static final CustomPayload.Id<ToggleCarefulBreakC2S> TOGGLE_CAREFUL_BREAK =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "toggle_careful_break"));

	public static final CustomPayload.Id<CarefulBreakStateS2C> CAREFUL_BREAK_STATE =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "careful_break_state"));

	public static final CustomPayload.Id<ShulkerStackStateS2C> SHULKER_STACK_STATE =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "shulker_stack_state"));

	public static final CustomPayload.Id<ToolWheelOpenC2S> TOOL_WHEEL_OPEN =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_open"));

	public static final CustomPayload.Id<ToolWheelSwapC2S> TOOL_WHEEL_SWAP =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_swap"));

	public static final CustomPayload.Id<ToolWheelAutoC2S> TOOL_WHEEL_AUTO =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_auto"));

	public static final CustomPayload.Id<ToolWheelModuleC2S> TOOL_WHEEL_MODULE =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_module"));

	public static final CustomPayload.Id<ToolWheelSyncS2C> TOOL_WHEEL_SYNC =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_sync"));

	public static final CustomPayload.Id<ToolWheelDefaultC2S> TOOL_WHEEL_DEFAULT =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_default"));

	public static final CustomPayload.Id<ToolWheelToolSlotC2S> TOOL_WHEEL_TOOL_SLOT =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_tool_slot"));

	public static final CustomPayload.Id<ToolWheelEnchPrefC2S> TOOL_WHEEL_ENCH_PREF =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_ench_pref"));

	public static final CustomPayload.Id<ToolWheelEnchPrefS2C> TOOL_WHEEL_ENCH_PREF_STATE =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "tool_wheel_ench_pref_state"));

	public static final CustomPayload.Id<SlotLockToggleC2S> SLOT_LOCK_TOGGLE =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "slot_lock_toggle"));

	public static final CustomPayload.Id<SlotLockConfigC2S> SLOT_LOCK_CONFIG =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "slot_lock_config"));

	public static final CustomPayload.Id<SlotLockSyncS2C> SLOT_LOCK_SYNC =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "slot_lock_sync"));

	public static final CustomPayload.Id<InspectRequestC2S> INSPECT_REQUEST =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "inspect_request"));

	public static final CustomPayload.Id<InspectDataS2C> INSPECT_DATA =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "inspect_data"));

	public static final CustomPayload.Id<ShadowedSlotsSyncS2C> SHADOWED_SLOTS_SYNC =
			new CustomPayload.Id<>(Identifier.of(Gestorage.MOD_ID, "shadowed_slots_sync"));

	public static final PacketCodec<PacketByteBuf, OpenEnderChestC2S> OPEN_ENDER_CHEST_CODEC =
			PacketCodec.unit(new OpenEnderChestC2S());

	public static final PacketCodec<PacketByteBuf, OpenConfigScreenS2C> OPEN_CONFIG_SCREEN_CODEC =
			PacketCodec.unit(new OpenConfigScreenS2C());

	public static final PacketCodec<PacketByteBuf, ToggleCarefulBreakC2S> TOGGLE_CAREFUL_BREAK_CODEC =
			PacketCodec.of(
					(ToggleCarefulBreakC2S p, PacketByteBuf buf) -> buf.writeInt(p.option()),
					buf -> new ToggleCarefulBreakC2S(buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, CarefulBreakStateS2C> CAREFUL_BREAK_STATE_CODEC =
			PacketCodec.of(
					(CarefulBreakStateS2C p, PacketByteBuf buf) -> {
						buf.writeBoolean(p.enabled());
						buf.writeBoolean(p.carefulBreak());
						buf.writeBoolean(p.carefulDrop());
						buf.writeBoolean(p.alwaysCareful());
						buf.writeBoolean(p.treeCapitator());
						buf.writeBoolean(p.betterHarvesting());
						buf.writeBoolean(p.autoReplantTrees());
						buf.writeBoolean(p.autoReplantCrops());
					},
					buf -> new CarefulBreakStateS2C(
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean()
					)
			);

	public static final PacketCodec<PacketByteBuf, ShulkerStackStateS2C> SHULKER_STACK_STATE_CODEC =
			PacketCodec.of(
					(ShulkerStackStateS2C p, PacketByteBuf buf) -> {
						buf.writeBoolean(p.enabled());
						// Reserved wire field; kept so the payload layout stays frozen.
						buf.writeBoolean(p.reserved());
					},
					buf -> new ShulkerStackStateS2C(buf.readBoolean(), buf.readBoolean())
			);

	public static final PacketCodec<RegistryByteBuf, ShadowedSlotsSyncS2C> SHADOWED_SLOTS_SYNC_CODEC =
			PacketCodec.tuple(
					PacketCodecs.VAR_INT, ShadowedSlotsSyncS2C::syncId,
					PacketCodecs.collection(ArrayList::new, PacketCodecs.VAR_INT), ShadowedSlotsSyncS2C::slots,
					PacketCodecs.BOOLEAN, ShadowedSlotsSyncS2C::cursorShadowed,
					ShadowedSlotsSyncS2C::new
			);

	public static final PacketCodec<PacketByteBuf, OpenEnderScreenS2C> OPEN_ENDER_SCREEN_CODEC =
			PacketCodec.of(
					(OpenEnderScreenS2C p, PacketByteBuf buf) -> buf.writeInt(p.sizeMode()),
					buf -> new OpenEnderScreenS2C(buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, EnderSizeChangedS2C> ENDER_SIZE_CHANGED_CODEC =
			PacketCodec.of(
					(EnderSizeChangedS2C p, PacketByteBuf buf) -> buf.writeInt(p.sizeMode()),
					buf -> new EnderSizeChangedS2C(buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, SortInventoryC2S> SORT_INVENTORY_CODEC =
			PacketCodec.of(
					(SortInventoryC2S p, PacketByteBuf buf) -> {
						buf.writeBoolean(p.mergeStacks());
						buf.writeBoolean(p.sortByName());
						buf.writeBoolean(p.sortDescending());
					},
					buf -> new SortInventoryC2S(
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean()
					)
			);

	public static final PacketCodec<PacketByteBuf, RefillRequestC2S> REFILL_REQUEST_CODEC =
			PacketCodec.of(
					(RefillRequestC2S p, PacketByteBuf buf) -> {
						buf.writeInt(p.sourceSlot());
						buf.writeString(p.sourceType(), 64);
						buf.writeInt(p.targetSlot());
						buf.writeString(p.targetType(), 64);
						buf.writeBoolean(p.reverseOrder());
					},
					buf -> new RefillRequestC2S(
						buf.readInt(),
						buf.readString(64),
						buf.readInt(),
						buf.readString(64),
						buf.readBoolean()
					)
			);

	public static final PacketCodec<PacketByteBuf, ToolWheelOpenC2S> TOOL_WHEEL_OPEN_CODEC =
			PacketCodec.unit(new ToolWheelOpenC2S());

	public static final PacketCodec<PacketByteBuf, ToolWheelSwapC2S> TOOL_WHEEL_SWAP_CODEC =
			PacketCodec.of(
					(ToolWheelSwapC2S p, PacketByteBuf buf) -> buf.writeInt(p.slot()),
					buf -> new ToolWheelSwapC2S(buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, ToolWheelAutoC2S> TOOL_WHEEL_AUTO_CODEC =
			PacketCodec.unit(new ToolWheelAutoC2S());

	public static final PacketCodec<PacketByteBuf, ToolWheelModuleC2S> TOOL_WHEEL_MODULE_CODEC =
			PacketCodec.of(
					(ToolWheelModuleC2S p, PacketByteBuf buf) -> buf.writeBoolean(p.enabled()),
					buf -> new ToolWheelModuleC2S(buf.readBoolean())
			);

	public static final PacketCodec<PacketByteBuf, ToolWheelDefaultC2S> TOOL_WHEEL_DEFAULT_CODEC =
			PacketCodec.of(
					(ToolWheelDefaultC2S p, PacketByteBuf buf) -> buf.writeInt(p.slot()),
					buf -> new ToolWheelDefaultC2S(buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, ToolWheelToolSlotC2S> TOOL_WHEEL_TOOL_SLOT_CODEC =
			PacketCodec.of(
					(ToolWheelToolSlotC2S p, PacketByteBuf buf) -> buf.writeInt(p.slot()),
					buf -> new ToolWheelToolSlotC2S(buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, ToolWheelEnchPrefC2S> TOOL_WHEEL_ENCH_PREF_CODEC =
			PacketCodec.of(
					(ToolWheelEnchPrefC2S p, PacketByteBuf buf) -> buf.writeInt(p.pref()),
					buf -> new ToolWheelEnchPrefC2S(buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, ToolWheelEnchPrefS2C> TOOL_WHEEL_ENCH_PREF_STATE_CODEC =
			PacketCodec.of(
					(ToolWheelEnchPrefS2C p, PacketByteBuf buf) -> buf.writeInt(p.pref()),
					buf -> new ToolWheelEnchPrefS2C(buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, SlotLockToggleC2S> SLOT_LOCK_TOGGLE_CODEC =
			PacketCodec.of(
					(SlotLockToggleC2S p, PacketByteBuf buf) -> {
						buf.writeInt(p.scope());
						buf.writeInt(p.slot());
					},
					buf -> new SlotLockToggleC2S(buf.readInt(), buf.readInt())
			);

	public static final PacketCodec<PacketByteBuf, SlotLockConfigC2S> SLOT_LOCK_CONFIG_CODEC =
			PacketCodec.of(
					(SlotLockConfigC2S p, PacketByteBuf buf) -> {
						buf.writeBoolean(p.enabled());
						buf.writeBoolean(p.sortingSkipsLockedSlots());
						buf.writeBoolean(p.preventDrop());
						buf.writeBoolean(p.preventUse());
					},
					buf -> new SlotLockConfigC2S(
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean(),
						buf.readBoolean()
					)
			);

	public static final PacketCodec<PacketByteBuf, SlotLockSyncS2C> SLOT_LOCK_SYNC_CODEC =
			PacketCodec.of(
					(SlotLockSyncS2C p, PacketByteBuf buf) -> {
						buf.writeIntArray(p.playerSlots());
						buf.writeIntArray(p.enderSlots());
					},
					buf -> new SlotLockSyncS2C(buf.readIntArray(), buf.readIntArray())
			);

	public static final PacketCodec<RegistryByteBuf, ToolWheelSyncS2C> TOOL_WHEEL_SYNC_CODEC =
			PacketCodec.of(
					(ToolWheelSyncS2C p, RegistryByteBuf buf) -> {
						for (int i = 0; i < ToolWheelState.SIZE; i++) {
							ItemStack.OPTIONAL_PACKET_CODEC.encode(buf, p.stacks()[i]);
						}
						buf.writeBoolean(p.autoTool());
						ItemStack.OPTIONAL_PACKET_CODEC.encode(buf, p.defaultTool());
						buf.writeInt(p.defaultSlot());
					},
					buf -> {
						ItemStack[] stacks = new ItemStack[ToolWheelState.SIZE];
						for (int i = 0; i < ToolWheelState.SIZE; i++) {
							stacks[i] = ItemStack.OPTIONAL_PACKET_CODEC.decode(buf);
						}
						boolean autoTool = buf.readBoolean();
						ItemStack defaultTool = ItemStack.OPTIONAL_PACKET_CODEC.decode(buf);
						return new ToolWheelSyncS2C(stacks, autoTool, defaultTool, buf.readInt());
					}
			);

	/**
	 * Inspector request: a block position or an entity id, plus a client-side
	 * request id so late replies for an older crosshair target can be discarded.
	 */
	public static final PacketCodec<PacketByteBuf, InspectRequestC2S> INSPECT_REQUEST_CODEC =
			PacketCodec.of(
					(InspectRequestC2S p, PacketByteBuf buf) -> {
						buf.writeInt(p.requestId());
						buf.writeBoolean(p.entity());
						if (p.entity()) {
							buf.writeInt(p.entityId());
						} else {
							buf.writeBlockPos(p.blockPos());
						}
					},
					buf -> {
						int requestId = buf.readInt();
						if (buf.readBoolean()) {
							return new InspectRequestC2S(requestId, true, BlockPos.ORIGIN, buf.readInt());
						}
						return new InspectRequestC2S(requestId, false, buf.readBlockPos(), -1);
					}
			);

	/** Inventory contents and info lines; items need a registry-aware buffer. */
	public static final PacketCodec<RegistryByteBuf, InspectDataS2C> INSPECT_DATA_CODEC =
			PacketCodec.of(
					(InspectDataS2C p, RegistryByteBuf buf) -> {
						buf.writeInt(p.requestId());
						buf.writeString(p.title(), 128);
						buf.writeInt(p.stacks().size());
						for (ItemStack stack : p.stacks()) {
							ItemStack.OPTIONAL_PACKET_CODEC.encode(buf, stack);
						}
						buf.writeInt(p.infoLines().size());
						for (String line : p.infoLines()) {
							buf.writeString(line, 256);
						}
						// Appended at the end: the icon of the target block or entity.
						ItemStack.OPTIONAL_PACKET_CODEC.encode(buf, p.icon());
					},
					buf -> {
						int requestId = buf.readInt();
						String title = buf.readString(128);
						// Clamp untrusted counts so a bad packet cannot allocate huge lists.
						int stackCount = Math.clamp(buf.readInt(), 0, 1024);
						List<ItemStack> stacks = new ArrayList<>(stackCount);
						for (int i = 0; i < stackCount; i++) {
							stacks.add(ItemStack.OPTIONAL_PACKET_CODEC.decode(buf));
						}
						int lineCount = Math.clamp(buf.readInt(), 0, 32);
						List<String> infoLines = new ArrayList<>(lineCount);
						for (int i = 0; i < lineCount; i++) {
							infoLines.add(buf.readString(256));
						}
						ItemStack icon = ItemStack.OPTIONAL_PACKET_CODEC.decode(buf);
						return new InspectDataS2C(requestId, title, stacks, infoLines, icon);
					}
			);

	public static void register() {
		// C2S first, then S2C; group each packet with its handler below.
		PayloadTypeRegistry.playC2S().register(OPEN_ENDER_CHEST, OPEN_ENDER_CHEST_CODEC);
		PayloadTypeRegistry.playS2C().register(OPEN_ENDER_SCREEN, OPEN_ENDER_SCREEN_CODEC);
		PayloadTypeRegistry.playS2C().register(ENDER_SIZE_CHANGED, ENDER_SIZE_CHANGED_CODEC);
		PayloadTypeRegistry.playS2C().register(OPEN_CONFIG_SCREEN, OPEN_CONFIG_SCREEN_CODEC);
		PayloadTypeRegistry.playC2S().register(REFILL_REQUEST, REFILL_REQUEST_CODEC);
		PayloadTypeRegistry.playC2S().register(SORT_INVENTORY, SORT_INVENTORY_CODEC);
		PayloadTypeRegistry.playC2S().register(TOGGLE_CAREFUL_BREAK, TOGGLE_CAREFUL_BREAK_CODEC);
		PayloadTypeRegistry.playS2C().register(CAREFUL_BREAK_STATE, CAREFUL_BREAK_STATE_CODEC);
		PayloadTypeRegistry.playS2C().register(SHULKER_STACK_STATE, SHULKER_STACK_STATE_CODEC);
		PayloadTypeRegistry.playC2S().register(TOOL_WHEEL_OPEN, TOOL_WHEEL_OPEN_CODEC);
		PayloadTypeRegistry.playC2S().register(TOOL_WHEEL_SWAP, TOOL_WHEEL_SWAP_CODEC);
		PayloadTypeRegistry.playC2S().register(TOOL_WHEEL_AUTO, TOOL_WHEEL_AUTO_CODEC);
		PayloadTypeRegistry.playC2S().register(TOOL_WHEEL_MODULE, TOOL_WHEEL_MODULE_CODEC);
		PayloadTypeRegistry.playC2S().register(TOOL_WHEEL_DEFAULT, TOOL_WHEEL_DEFAULT_CODEC);
		PayloadTypeRegistry.playC2S().register(TOOL_WHEEL_TOOL_SLOT, TOOL_WHEEL_TOOL_SLOT_CODEC);
		PayloadTypeRegistry.playC2S().register(TOOL_WHEEL_ENCH_PREF, TOOL_WHEEL_ENCH_PREF_CODEC);
		PayloadTypeRegistry.playS2C().register(TOOL_WHEEL_ENCH_PREF_STATE, TOOL_WHEEL_ENCH_PREF_STATE_CODEC);
		PayloadTypeRegistry.playS2C().register(TOOL_WHEEL_SYNC, TOOL_WHEEL_SYNC_CODEC);
		PayloadTypeRegistry.playC2S().register(SLOT_LOCK_TOGGLE, SLOT_LOCK_TOGGLE_CODEC);
		PayloadTypeRegistry.playC2S().register(SLOT_LOCK_CONFIG, SLOT_LOCK_CONFIG_CODEC);
		PayloadTypeRegistry.playS2C().register(SLOT_LOCK_SYNC, SLOT_LOCK_SYNC_CODEC);
		PayloadTypeRegistry.playC2S().register(INSPECT_REQUEST, INSPECT_REQUEST_CODEC);
		PayloadTypeRegistry.playS2C().register(INSPECT_DATA, INSPECT_DATA_CODEC);
		PayloadTypeRegistry.playS2C().register(SHADOWED_SLOTS_SYNC, SHADOWED_SLOTS_SYNC_CODEC);

		// Each receiver is bound to its handler class (one static handle() per packet).
		ServerPlayNetworking.registerGlobalReceiver(OPEN_ENDER_CHEST, OpenEnderChestC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(REFILL_REQUEST, RefillRequestC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(SORT_INVENTORY, SortInventoryC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(TOGGLE_CAREFUL_BREAK, ToggleCarefulBreakC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(TOOL_WHEEL_OPEN, ToolWheelOpenC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(TOOL_WHEEL_SWAP, ToolWheelSwapC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(TOOL_WHEEL_AUTO, ToolWheelAutoC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(TOOL_WHEEL_MODULE, ToolWheelModuleC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(TOOL_WHEEL_DEFAULT, ToolWheelDefaultC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(TOOL_WHEEL_TOOL_SLOT, ToolWheelToolSlotC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(TOOL_WHEEL_ENCH_PREF, ToolWheelEnchPrefC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(SLOT_LOCK_TOGGLE, SlotLockToggleC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(SLOT_LOCK_CONFIG, SlotLockConfigC2SPacket::handle);
		ServerPlayNetworking.registerGlobalReceiver(INSPECT_REQUEST, InspectRequestC2SPacket::handle);
	}

	public record OpenEnderChestC2S() implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return OPEN_ENDER_CHEST;
		}
	}

	public record OpenConfigScreenS2C() implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return OPEN_CONFIG_SCREEN;
		}
	}

	public record OpenEnderScreenS2C(int sizeMode) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return OPEN_ENDER_SCREEN;
		}
	}

	public record EnderSizeChangedS2C(int sizeMode) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return ENDER_SIZE_CHANGED;
		}
	}

	public record RefillRequestC2S(int sourceSlot, String sourceType, int targetSlot, String targetType, boolean reverseOrder) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return REFILL_REQUEST;
		}
	}

	public record SortInventoryC2S(boolean mergeStacks, boolean sortByName, boolean sortDescending) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return SORT_INVENTORY;
		}
	}

	public record ToggleCarefulBreakC2S(int option) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOGGLE_CAREFUL_BREAK;
		}
	}

	public record CarefulBreakStateS2C(boolean enabled, boolean carefulBreak, boolean carefulDrop,
			boolean alwaysCareful, boolean treeCapitator, boolean betterHarvesting,
			boolean autoReplantTrees, boolean autoReplantCrops) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return CAREFUL_BREAK_STATE;
		}
	}

	/**
	 * Mirrors the {@code gestorage:stackable_shulkers} game rule to clients, which do
	 * not receive game rules from the server on Minecraft 1.21.11. The second boolean
	 * is a reserved field from the retired hopper rule: it stays in the payload, is
	 * always sent as {@code false} and is ignored by clients.
	 */
	public record ShulkerStackStateS2C(boolean enabled, boolean reserved) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return SHULKER_STACK_STATE;
		}
	}

	public record ToolWheelOpenC2S() implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_OPEN;
		}
	}

	public record ToolWheelSwapC2S(int slot) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_SWAP;
		}
	}

	public record ToolWheelAutoC2S() implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_AUTO;
		}
	}

	/**
	 * {@code enabled} mirrors the client module flag so the server can stop the
	 * server-authoritative Auto Tool when the whole module is switched off. Sent
	 * whenever the module toggle changes, from the keybind and the config screen.
	 */
	public record ToolWheelModuleC2S(boolean enabled) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_MODULE;
		}
	}

	/**
	 * Reserved, no longer sent: the Auto Tool default tool was removed in favour of
	 * the session tool captured when Auto Tool is activated.
	 */
	public record ToolWheelDefaultC2S(int slot) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_DEFAULT;
		}
	}

	/**
	 * {@code slot} is the hotbar index Auto Tool must swap into, or {@code -1} to follow the
	 * selected slot. Only the {@code /gestorage toolslot} command writes it.
	 */
	public record ToolWheelToolSlotC2S(int slot) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_TOOL_SLOT;
		}
	}

	/**
	 * {@code defaultTool} is reserved and always sent empty: the field stays in the payload
	 * so the released wire format does not change.
	 */
	public record ToolWheelSyncS2C(ItemStack[] stacks, boolean autoTool, ItemStack defaultTool, int defaultSlot)
			implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_SYNC;
		}
	}

	/**
	 * {@code pref} is the enchantment Auto Tool prefers for the block being mined: one
	 * of {@link ModConstants#ENCH_PREF_NONE}, {@link ModConstants#ENCH_PREF_FORTUNE} or
	 * {@link ModConstants#ENCH_PREF_SILK_TOUCH}. Out-of-range values are ignored by the
	 * server.
	 */
	public record ToolWheelEnchPrefC2S(int pref) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_ENCH_PREF;
		}
	}

	/** Mirrors the server-authoritative enchantment preference to the owning client. */
	public record ToolWheelEnchPrefS2C(int pref) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return TOOL_WHEEL_ENCH_PREF_STATE;
		}
	}

	/**
	 * Toggles one lock. {@code scope} is one of the {@code SLOT_SCOPE_*} constants
	 * and {@code slot} is that scope's inventory index; the server validates both
	 * against the player's currently open screen before touching the state.
	 */
	public record SlotLockToggleC2S(int scope, int slot) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return SLOT_LOCK_TOGGLE;
		}
	}

	/**
	 * Per-player module switches. Sent on join and whenever the client config
	 * changes, so the server enforces exactly what the owner sees in the UI.
	 */
	public record SlotLockConfigC2S(boolean enabled, boolean sortingSkipsLockedSlots,
			boolean preventDrop, boolean preventUse) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return SLOT_LOCK_CONFIG;
		}
	}

	/** Full lock set for both scopes, used to draw the client-side borders. */
	public record SlotLockSyncS2C(int[] playerSlots, int[] enderSlots) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return SLOT_LOCK_SYNC;
		}
	}

	/** Server-detected shadowed slot indices for the currently open screen. */
	public record ShadowedSlotsSyncS2C(int syncId, List<Integer> slots, boolean cursorShadowed) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return SHADOWED_SLOTS_SYNC;
		}
	}

	/** Crosshair target of an inspector request; unused fields are sent as defaults. */
	public record InspectRequestC2S(int requestId, boolean entity, BlockPos blockPos, int entityId)
			implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return INSPECT_REQUEST;
		}
	}

	/** Item stacks, info lines and a target icon for one request, resolved by the server. */
	public record InspectDataS2C(int requestId, String title, List<ItemStack> stacks, List<String> infoLines,
								 ItemStack icon) implements CustomPayload {
		@Override
		public Id<? extends CustomPayload> getId() {
			return INSPECT_DATA;
		}
	}
}
