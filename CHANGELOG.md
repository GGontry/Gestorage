# 6.0.1

## Changed

- **Stackable Shulkers is now one global rule.** `/gestorage shulkerstack true` makes empty shulkers stack everywhere, including hoppers and hopper minecarts; `/gestorage shulkerstack false` restores the vanilla limit of 1. The old `players` / `hoppers` command syntax, the `gestorage:hopper_stackable_shulkers` game rule and the hopper-specific compatibility machinery are gone (the legacy rule key is ignored on upgraded worlds). The state packet keeps its reserved boolean so the wire format is unchanged.

## Fixed

- **Tree Capitator no longer destroys a neighbouring tree's canopy.** Leaf ownership now uses vanilla's own `LeavesBlock.DISTANCE` value: a leaf is only removed when the closest felled log is exactly as near as the distance vanilla recorded when the tree grew. A leaf whose nearest log belongs to another tree is left standing instead of being swept up by a simple radius check.
- **Tree Capitator works again in dense forests.** When every leaf near a tree was also within range of a neighbouring tree's log, the canopy filter left no leaves at all and the whole tree was skipped, including its logs. The connected logs of a real tree are now still felled in that case; the filter only decides which leaves are removed. The leaf search now covers vanilla's full 6-block decay range (was 3), so outer leaves no longer hang in the air, and the safety cap was raised so large trees are not cut short.
- **Inspector no longer shows a "No target" panel when aiming at air.** A missed crosshair raycast is technically a block hit at the end of the reach distance, so the Inspector used to request that far-away air block and display the server's "No target" fallback. Missed hits are now ignored and the HUD stays hidden until the crosshair is on an actual block or entity.
- **Inspector Toggle Mode can be turned off reliably.** Turning the module off reset the key's previous-pressed state while the key was still held, which immediately toggled it back on. The toggle latch now changes only on a real key press.
- **Tree Capitator no longer removes player-placed wood.** A log group is only felled when at least one non-persistent leaf (world-generated or grown from a sapling/bone meal) is owned by that group, based on vanilla `LeavesBlock.DISTANCE`. Player log builds are left standing, including builds placed near a natural forest.
