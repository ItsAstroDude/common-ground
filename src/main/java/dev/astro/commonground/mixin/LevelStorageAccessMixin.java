package dev.astro.commonground.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.astro.commonground.CommonGround;
import dev.astro.commonground.SharedPaths;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.file.Path;

/** Shared-world backups go to the shared backups folder, so every instance sees them. */
@Mixin(LevelStorageSource.LevelStorageAccess.class)
abstract class LevelStorageAccessMixin {
	@Shadow @Final private String levelId;

	@WrapOperation(method = "makeWorldBackup", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelStorageSource;getBackupPath()Ljava/nio/file/Path;"))
	private Path commonground$sharedBackups(LevelStorageSource source, Operation<Path> original) {
		if (SharedPaths.isSharedId(levelId) && SharedPaths.isInstanceSource(source.getBaseDir())) {
			CommonGround.debug("Backing up {} to {}", levelId, SharedPaths.backupsDir());
			return SharedPaths.backupsDir();
		}
		return original.call(source);
	}
}
