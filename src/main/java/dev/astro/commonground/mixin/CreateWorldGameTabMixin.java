package dev.astro.commonground.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.astro.commonground.SharedCreateToggle;
import dev.astro.commonground.SharedPaths;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** "Shared folder: ON/OFF" at the bottom of the Create World screen's Game tab. */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
abstract class CreateWorldGameTabMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	private void commonground$sharedToggle(CreateWorldScreen screen, CallbackInfo ci, @Local GridLayout.RowHelper helper) {
		if (!SharedPaths.enabled()) {
			return;
		}
		SharedCreateToggle toggle = (SharedCreateToggle) screen.getUiState();
		helper.addChild(CycleButton.onOffBuilder(toggle.commonground$isShared())
				.withTooltip(state -> Tooltip.create(Component.translatable("commonground.create.shared.tooltip", SharedPaths.savesDir().toString())))
				.create(0, 0, 210, 20, Component.translatable("commonground.create.shared"), (button, state) -> toggle.commonground$setShared(state)));
	}
}
