package com.gontry.gestorage.mixin;

import com.gontry.gestorage.careful.PlacedLogs;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemMixin {
	/**
	 * Runs only after a block was actually placed (vanilla calls it once the state
	 * at {@code pos} matches the placed block). Recording the log here, instead of
	 * inspecting the item, keeps every other placement path (dispensers, sapling
	 * growth, world generation) out of the player-placed set.
	 */
	@Inject(method = "postPlacement", at = @At("HEAD"))
	private void gestorage$trackPlacedLog(BlockPos pos, World world, PlayerEntity player, ItemStack stack,
			BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (player == null) return;
		if (!(world instanceof ServerWorld serverWorld)) return;
		if (!state.isIn(BlockTags.LOGS)) return;
		PlacedLogs.record(serverWorld, pos);
	}
}
