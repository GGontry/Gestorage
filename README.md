# Gestorage

[![Mod Loader](https://img.shields.io/badge/Modloader-Fabric-blue)](https://fabricmc.net/)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-ea5b2b)](https://www.minecraft.net/)
[![License](https://img.shields.io/badge/License-MIT-green)](LICENSE)

**Gestorage** is a modular Fabric mod (Minecraft 1.21.11) that improves player storage and inventory management. It is an ecosystem of independent modules that can be enabled and disabled individually, so you only install the mechanics you actually want.

All modules ship **disabled by default** and are activated from the in-game config screen (`/gestorage config`), by keybind, or by editing `config/gestorage/`.

Every assignable key accepts a modifier on its own, not just as a prefix: while capturing, press and release a single modifier (for example **Left Alt**) to bind it alone, or hold it and press another key for a combination. Side-specific modifiers are stored as `left_alt`, `right_ctrl`, etc. in the config files. Configured modifiers are required when the key is pressed, but any other modifier held at the same time (for example **Shift** while sneaking) is ignored, so every binding works in that situation.

---

## Features

| Module | What it does |
|---|---|
| **Expanded Ender Chest** | Grows the ender chest from 27 to 54 (Large) or 228 (Extra Large) slots, selectable server-wide via a game rule, with per-player overflow persistence and keybind access. |
| **Shulker Restock** | Auto-refill for inventories: bind a hotbar/inventory slot to a shulker box and it is topped up automatically when it runs low. |
| **Stackable Shulkers** | Empty shulker boxes stack up to 64 everywhere (players, hoppers and hopper minecarts) with one server-wide rule. Controlled with `/gestorage shulkerstack true\|false`. |
| **Storage Overlay** | Informational panel shown next to any open inventory (including the player inventory, crafting table and furnaces): inventory name, item name, stack counts, item counts and free-slot count. |
| **Inventory Sorting** | Sort button and keybind for containers, shulker boxes, ender chests and the player inventory, with configurable merge, name and direction options. |
| **Slot Lock** | Hold a key to mark inventory or ender chest slots as locked (red border). Locked slots can be skipped by sorting and protected from drop/use. |
| **Inspector** | Hold or toggle a key to preview the inventory under your crosshair (blocks and entities), with an optional info box for any targeted block or entity. |
| **Careful Break** | Per-player, permission-gated mining suite: careful break to hand, careful drop to inventory, tree capitator, better harvesting (cactus/sugarcane/bamboo/kelp chains) and auto replant for trees and crops. |
| **Tool Wheel** | Radial tool selector bound to a key: a persistent 9-slot wheel that swaps real items between the wheel and your hand, with an optional server-side Auto Tool that instantly swaps the best tool while mining. |
| **Shadowing Helper** | Server-detected visual indicators for shadowed item stacks (one stack instance shared by multiple slots/cursor): cyan outline and tooltip marker. Tested with AntiShadowPatch; focused on working best with that mod. |

---

## Module details

### Expanded Ender Chest

- Three storage tiers, chosen server-wide with the `gestorage:ender_chest_size` game rule: Normal (27), Large (54) and Extra Large (228 slots).
- Overflow items beyond the vanilla 27 slots are stored per player and persist across sessions (NBT state, versioned with backups).
- A configurable keybind opens your ender chest from anywhere, without needing an item.
- Also accessible with `/gestorage endersize [normal|large|extra_large]` (requires OP level 2).

### Shulker Restock

- Mark two slots (source shulker and target) with the configured marking key to create a persistent per-world link.
- The target slot is refilled from the shulker up to default stack size whenever it falls below the configured threshold, with adaptive back-off.
- **Reverse Order** — choose whether items are pulled from the first shulker slot to the last (default) or from the last to the first. Available in the module settings and as its own assignable keybind.
- Links are client-side and stored in each player's own `config/gestorage/links.json`, grouped by world key rather than by UUID. The server neither stores nor uses them.

### Stackable Shulkers

- Empty shulker boxes behave like any other item (stack to 64) while non-empty ones keep their usual stack limit of 1. Shulkers carrying a loot table (the ones found in structure chests) count as non-empty and never stack, so placing one cannot duplicate its loot.
- Modded shulkers that already define a different `MAX_STACK_SIZE` keep that limit instead of being forced to 64.
- One server-wide rule controls every context: with it on, empty shulkers stack up to 64 in player inventories, containers, hoppers and hopper minecarts; with it off they keep the vanilla limit of 1 everywhere. There is no separate hopper setting.
- This also works with Lithium: Gestorage registers Lithium's hopper stack lists and invalidates their cached full-slot count when the rule changes, so toggling it does not leave a stale count behind.
- Turning stacking off splits any existing over-max stacks in the player inventory, cursor and ender chest into singles; whatever does not fit is dropped at the player's feet. The same cleanup runs when joining a world whose rule is already off.
- Server-authoritative and server-wide, like the ender chest size: turn it on with `/gestorage shulkerstack true`, off with `/gestorage shulkerstack false`, and check it with `/gestorage shulkerstack` (changing it requires OP level 2). It is the `gestorage:stackable_shulkers` game rule, so plain `/gamerule` works too when run in the overworld, and every client is told about a change right away so GUI limits match the server. The `/gestorage` command always targets the overworld rules, so it works from any dimension.
- There is no config entry for it: it used to be toggled from the config screen, and if you had it enabled your old `shulker_stack.json` is imported into the game rule the first time you start your world.
- Upgrading a 1.21.1 world keeps its settings: the value saved under the old `gestorage:stackableShulkers` name is imported once into the new snake_case rule. The retired hopper-specific rule is not imported. Vanilla logs the old keys it has to drop while opening the world; that message is expected.

### Storage Overlay

- Renders a panel adjacent to the open inventory showing inventory name, hovered item name, icon, stack and item counts, and remaining free slots. It works in the player inventory, crafting table and furnace screens, including when their recipe book is open (the panel then moves to the right side).
- Every element can be shown or hidden individually, each with its own assignable toggle keybind.

### Inventory Sorting

- One-click sort for player inventory (main inventory only; hotbar and armor untouched), chests, ender chests and shulker boxes.
- Options: merge stacks, sort by name, sort order (ascending/descending), and per-inventory-type blocking.
- The server validates the sorted range, so this works consistently regardless of who is hosting.

### Slot Lock

- Enable the module, bind a **lock key**, then hold that key while left-clicking a slot to toggle its lock. Lockable slots are the whole player inventory (main inventory, hotbar, armor and offhand) and the ender chest slots while an ender chest is open.
- Holding the key outlines every lockable slot in **yellow**; locked slots always show a **red** outline. Locking a slot does not stop you from moving the item yourself: it only feeds the sorting, drop and use options below.
- **Sorting Skips Locks** — the sort button ignores locked slots and packs the remaining items around them.
- **Prevent Drop** — blocks Q drops and drag-out drops from locked slots. **Prevent Use** — blocks right-click use and block placement with an item in a locked hand. It does not block attacks, and opening chests or doors still works.
- Locks are stored per player and per world, and are server-authoritative: the client only mirrors the lock set to draw the borders.

### Inspector

- Enable the module and bind an **Inspect Key** (modifiers can be bound alone or with another key, and other modifiers held at the same time do not block it). In **Press** mode (default, `toggleMode=false`) the preview is visible only while the key is held; in **Toggle Mode** each press turns it on or off. Aiming at air shows no panel at all; the preview appears only while the crosshair is on a block or entity. Requests retry after 3 ticks, time out after 20 ticks, and the last 32 targets are cached per dimension with a 5-tick refresh.
- Looking at a block or entity with an inventory shows a live grid of its contents inside a single framed panel (no separate box around every slot), with the target's own icon beside its name (the block's picked item, or the entity's spawn egg). The vanilla crosshair picks the target and the server resolves its contents without re-checking reach, so anything you can select works from any angle: chests, hoppers, shulker boxes, storage minecarts and other inventory blocks/entities. Double chests always show their full 54 slots, no matter which half you aim at, even if the chest is covered by a block or a cat. Mob inventories (villagers, piglins, pillagers, allays) and player inventories, including fake players, are shown too. It also works with **Tweakeroo freecam**, including with its player-inputs option enabled: the Inspector picks the target from the camera itself, so you can inspect blocks and entities while flying the camera away from your body.
- The preview and the optional **Show Info Box** use the mod's translucent GUI texture and share the same centered width, so the whole panel stays symmetric. The info box adds the target's name, id, position, block state properties or health, and inventory size; it also works for targets without an inventory, including ordinary blocks and entities.
- All settings live in `inspector.json5`; the module is off by default.

### Careful Break

Per-player, server-authoritative flags, synced to each player's own client. Only players with permission can change their own copy; for everyone else the options show as off and have no effect. All eight toggles are independent and available in the config screen:

- **Enabled** — master switch; while it is off, none of the other options apply.
- **Careful Break** — while sneaking, mined block drops go straight into your inventory.
- **Careful Drop** — while sneaking, entity drops (items, loot tables, worn equipment, minecart contents) go straight into your inventory instead of being scattered.
- **Always Careful** — applies both careful behaviours without needing to sneak.
- **Tree Capitator** — fell whole trees by breaking the base log (with tree/leaf caps). Only world-generated trees and trees grown from a sapling (including with bone meal) are felled. Every log a player places is remembered per world and never removed, even when it touches leaves or is connected to a natural trunk. Leaves still supported by a neighbouring tree are left untouched.
- **Better Harvesting** — break entire cactus, sugarcane, bamboo and kelp chains in one swing.
- **Auto Replant Trees** — automatically replant trees after harvesting.
- **Auto Replant Crops** — automatically replant crops after harvesting.

Tree Capitator, Better Harvesting and both Auto Replant options only apply while careful block collection is active (Careful Break while sneaking, or Always Careful).

Operators and the singleplayer host can always toggle their own options. On a server, an operator grants permission to specific players with `/gestorage careful allow <player>` (revoke with `deny`) or to everyone with `/gestorage careful allowall on`. Settings are stored per UUID in `config/gestorage/careful_break.json` and follow the player across worlds; fake players never have a profile, so they are never affected.

### Tool Wheel

- A radial HUD wheel (9 slots) opened with a keybind; click to swap a real item between the wheel and your main hand. The wheel contents are saved per player and follow you across sessions and dimensions.
- **Auto Tool** (server-authoritative per player): on `START_DESTROY_BLOCK` the best tool in the wheel is instantly swapped into your hand, re-evaluated on every block you start mining, and one second after mining stops the swap is undone: whatever the tool slot held goes back into it and the tool goes back into the wheel. Changing hotbar slots while Auto Tool works is never fought over, and turning Auto Tool off mid-vein returns the item immediately.
- An **enchantment preference** (`None` / `Fortune` / `Silk Touch`) makes Auto Tool pick a wheel tool carrying that enchantment whenever it can break the block, even against a faster tool without it; when no preferred tool can break the block it falls back to the fastest one.
- `/gestorage toolslot <1-9|clear>` pins the hotbar slot Auto Tool swaps into.
- Per-player storage is persisted in the overworld (`gestorage_tool_wheel_<uuid>`) and synced to the owner on join and after every change.

### Shadowing Helper

- Shows visual indicators for shadowed item stacks (one item stack instance shared by multiple slots/cursor), the form produced by AntiShadowPatch's item shadowing.
- Detection is resolved on the server and mirrored to the client, because synchronized slot updates send copies and cannot preserve that shared reference on their own. Once a stack is seen as shadowed, it stays marked (by reference) so the indicator still shows when only one copy is visible (for example, the other copy is in a closed chest).
- When enabled from the config menu, it can draw a **cyan outline** around shadowed slots and add a **“Shadowed”** line to the item tooltip.
- If several Gestorage outlines land on the same slot (Slot Lock, Shulker Restock and Shadowing Helper), they nest inside one another in that priority order: each smaller border sits flush against the larger one, with no gap and no overlap.
- This module is visual-only. It was tested with **AntiShadowPatch** and its detection is focused on working best with that mod.

### Replay playback

- While a Flashback replay is playing back, Gestorage ignores every keybind and sends no client-to-server packets of its own: no menu opens, sorting, restock refills or toggles. The replay's playback server is a normal integrated server that accepts modded packets, so acting there would open Gestorage menus inside the recording view, as if the recording had replayed the opening.
- Flashback is optional. Without it, and during normal play or recording, Gestorage behaves exactly as before.

---

## Requirements

- Minecraft **1.21.11**
- Fabric Loader **>= 0.20.1**
- Fabric API **0.141.6+1.21.11** (or newer for the same Minecraft version)
- owo-lib **0.13.0+1.21.11** (required — the mod bundles a sentinel that warns you when it is missing)
- Mod Menu **17.0.1** (optional, only adds the config-screen button)

---

## Installation

1. Install **Fabric Loader** for Minecraft 1.21.11.
2. Install the matching **Fabric API** version.
3. Download the latest **Gestorage** release from the [Releases page](../../releases).
4. Drop the `.jar` file into your `.minecraft/mods` directory.
5. Launch the game. Modules are off by default — open the config screen with `/gestorage config` (or Mod Menu) to enable them.

---

## Configuration

All configuration lives in `config/gestorage/`:

| File | Purpose |
|---|---|
| `ender_chest.json5` | Ender chest access keybind and module enabled flag |
| `shulker_refill.json5` | Refill threshold, refill order, marking key and module enabled flag |
| `storage_overlay.json5` | Overlay element visibility and toggle keybinds |
| `inventory_sorting.json5` | Sorting options and toggle keybinds |
| `slot_lock.json5` | Slot Lock key, behaviour switches and module enabled flag |
| `inspector.json5` | Inspect key, press/toggle mode, info box and module enabled flag |
| `careful_break.json` | Per-player Careful Break flags and permissions (written by the server only) |
| `careful_break_keybinds.json` | Client-side Careful Break keybinds |
| `tool_wheel.json5` | Tool Wheel keys and module enabled flag |
| `shadowing_helper.json5` | Shadowing Helper visual toggles (outline/tooltip) |
| `links.json` | Client-side Shulker link definitions grouped by world |

The config screen draws its window, buttons and checkboxes with real transparency, so it blends with the world behind it without an external translucency mod.

### Commands and game rules

- `/gestorage config` — opens the in-game config screen.
- `/gestorage endersize [normal|large|extra_large]` — sets the `gestorage:ender_chest_size` game rule (OP level 2).
- `/gestorage shulkerstack` — reports whether empty shulker stacking is on.
- `/gestorage shulkerstack [true|false]` — turns global empty-shulker stacking (players and hoppers) on or off (OP level 2).
- `/gestorage toolslot [<1-9>|clear]` — pins (or unpins) the hotbar slot Auto Tool swaps into. Personal, no OP level needed.
- `/gestorage careful allow <players>` — lets those players change their own Careful Break options (OP level 2).
- `/gestorage careful deny <players>` — revokes that permission and turns their saved options off (OP level 2).
- `/gestorage careful allowall [on|off]` — lets every player change their own Careful Break options (OP level 2); without an argument it reports the current state.
- `/gestorage careful list` — reports whether everyone is allowed and lists explicitly allowed players (OP level 2).
- Game rule `gestorage:ender_chest_size` — accepts `0` (normal), `1` (large) or `2` (extra large); the game rule is the single authority for the ender chest size on the server.
- Game rule `gestorage:stackable_shulkers` — `true`/`false`, the single authority for Stackable Shulkers on the server.

Game rules use snake_case because 1.21.11 requires rule ids to be valid identifiers (no uppercase letters), the same way vanilla renamed all of its own rules. Worlds from the 1.21.1 line keep their values: the old camelCase keys are imported automatically on first load (the retired hopper-specific rule is ignored). Although 1.21.11 stores game rules per dimension, Gestorage's two rules keep their 1.21.1 server-wide meaning: the mod always reads and writes the overworld copy, so a change applies in every dimension.

---

## Feedback & Contributions

Gestorage is actively developed. If you run into an issue, have a feature idea, or want to contribute to the code, open an **Issue** or submit a **Pull Request**.

---

## License

Released under the [MIT License](LICENSE).
