package dev.astro.commonground.mixin;

import dev.astro.commonground.SharedPaths;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;

/** A folder inside the shared saves folder reports the level ID {@code shared@<folder>}. */
@Mixin(LevelStorageSource.LevelDirectory.class)
abstract class LevelDirectoryMixin {
	@Shadow @Final private Path path;

	@Inject(method = "directoryName", at = @At("HEAD"), cancellable = true)
	private void commonground$sharedId(CallbackInfoReturnable<String> cir) {
		if (SharedPaths.isInShared(path)) {
			cir.setReturnValue(SharedPaths.PREFIX + path.getFileName());
		}
	}
}
