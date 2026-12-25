package com.gontry.gestorage.mixin;

import com.gontry.gestorage.client.ShadowingHelperRenderer;
import com.gontry.gestorage.client.config.ModuleConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ItemStack.class)
public class ItemStackTooltipMixin {
	@Inject(method = "getTooltip", at = @At("RETURN"), cancellable = true)
	private void gestorage$addShadowedTooltip(Item.TooltipContext context, PlayerEntity player, TooltipType type, CallbackInfoReturnable<List<Text>> cir) {
		if (!ModuleConfig.shadowingHelper().enabled()) return;
		if (!ModuleConfig.shadowingHelper().showTooltip()) return;

		MinecraftClient client = MinecraftClient.getInstance();
		if (!(client.currentScreen instanceof HandledScreen<?> screen)) return;

		ItemStack self = (ItemStack) (Object) this;
		if (!ShadowingHelperRenderer.isShadowedStack(self, screen)) return;

		List<Text> tooltip = new ArrayList<>(cir.getReturnValue());
		tooltip.add(Text.translatable("gestorage.shadowing_helper.tooltip").formatted(Formatting.DARK_AQUA));
		cir.setReturnValue(tooltip);
	}
}
