package dev.astro.commonground.mixin;

import dev.astro.commonground.CommonGround;
import dev.astro.commonground.SharedPaths;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Mixin(LevelStorageSource.class)
abstract class LevelStorageSourceMixin {
	@Shadow @Final private Path baseDir;

	@Inject(method = "getLevelPath", at = @At("HEAD"), cancellable = true)
	private void commonground$sharedPath(String levelId, CallbackInfoReturnable<Path> cir) {
		if (SharedPaths.isInstanceSource(baseDir)) {
			Path shared = SharedPaths.pathOf(levelId);
			if (shared != null) {
				cir.setReturnValue(shared);
			}
		}
	}

	@Inject(method = "findLevelCandidates", at = @At("RETURN"), cancellable = true)
	private void commonground$addShared(CallbackInfoReturnable<LevelStorageSource.LevelCandidates> cir) {
		if (!SharedPaths.isInstanceSource(baseDir)) {
			return;
		}
		List<LevelStorageSource.LevelDirectory> shared = SharedPaths.candidates();
		CommonGround.debug("Listing {} shared world(s) from {}", shared.size(), SharedPaths.savesDir());
		List<LevelStorageSource.LevelDirectory> all = new ArrayList<>(cir.getReturnValue().levels());
		all.addAll(shared);
		cir.setReturnValue(new LevelStorageSource.LevelCandidates(all));
	}
}
