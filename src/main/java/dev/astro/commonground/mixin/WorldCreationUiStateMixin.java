package dev.astro.commonground.mixin;

import dev.astro.commonground.SharedCreateToggle;
import dev.astro.commonground.SharedPaths;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** With the toggle on, the target folder becomes {@code shared@<free name in the shared folder>}. */
@Mixin(WorldCreationUiState.class)
abstract class WorldCreationUiStateMixin implements SharedCreateToggle {
	@Unique private boolean commonground$shared;

	@Shadow public abstract String getName();

	@Shadow public abstract void setName(String name);

	@Override
	public boolean commonground$isShared() {
		return commonground$shared;
	}

	@Override
	public void commonground$setShared(boolean shared) {
		commonground$shared = shared;
		setName(getName()); // recomputes the target folder and notifies the screen
	}

	@Inject(method = "findResultFolder", at = @At("HEAD"), cancellable = true)
	private void commonground$sharedFolder(String name, CallbackInfoReturnable<String> cir) {
		if (commonground$shared && SharedPaths.enabled()) {
			cir.setReturnValue(SharedPaths.PREFIX + SharedPaths.availableName(name));
		}
	}
}
