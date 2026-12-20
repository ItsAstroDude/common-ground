package dev.astro.commonground.mixin;

import com.mojang.serialization.Dynamic;
import dev.astro.commonground.CommonGround;
import dev.astro.commonground.CommonGroundConfig;
import dev.astro.commonground.SharedPaths;
import dev.astro.commonground.Stamp;
import dev.astro.commonground.ui.MissingModsScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Mixin(WorldOpenFlows.class)
abstract class WorldOpenFlowsMixin {
	@Shadow @Final private Minecraft minecraft;
	@Shadow @Final private LevelStorageSource levelSource;
	/** Set after "Back up & open anyway" so the re-entered openWorld skips the mod check once. */
	@Unique private static boolean commonground$skipModCheck;

	@Shadow public abstract void openWorld(String levelId, Runnable onCancel);

	@Inject(method = "openWorld", at = @At("HEAD"), cancellable = true)
	private void commonground$checkMods(String levelId, Runnable onCancel, CallbackInfo ci) {
		if (commonground$skipModCheck) {
			commonground$skipModCheck = false;
			return;
		}
		Path dir = SharedPaths.isInstanceSource(levelSource.getBaseDir()) ? SharedPaths.pathOf(levelId) : null;
		Stamp stamp = dir == null ? null : Stamp.read(dir);
		if (stamp == null) {
			return;
		}
		List<Stamp.Mod> missing = stamp.missing(FabricLoader.getInstance()::isModLoaded);
		CommonGround.debug("Opening {}: stamp from {} lists {}, missing {}", levelId, stamp.minecraft(), stamp.mods().keySet(), missing);
		if (missing.isEmpty()) {
			return;
		}
		ci.cancel();
		minecraft.gui.setScreen(new MissingModsScreen(dir.getFileName().toString(), missing, open -> {
			if (!open) {
				onCancel.run();
				return;
			}
			LevelStorageSource.LevelStorageAccess access;
			try {
				access = levelSource.createAccess(levelId);
			} catch (IOException e) { // locked by another instance, most likely
				CommonGround.LOGGER.warn("[CommonGround] Could not open {} for backup", levelId, e);
				minecraft.gui.setScreen(new AlertScreen(onCancel, Component.translatable("commonground.missing.backupFailed"), Component.literal(String.valueOf(e.getMessage()))));
				return;
			}
			EditWorldScreen.makeBackupAndShowToast(access).thenAcceptAsync(backedUp -> {
				access.safeClose();
				if (backedUp) {
					CommonGround.debug("Backed up {}, opening despite missing mods", levelId);
					commonground$skipModCheck = true;
					openWorld(levelId, onCancel);
				} else { // vanilla already showed a "backup failed" toast; never open without the backup
					onCancel.run();
				}
			}, minecraft);
		}));
	}

	/** Vanilla only warns about a world from a newer version; for shared worlds this refuses (config). */
	@Inject(method = "openWorldCheckVersionCompatibility", at = @At("HEAD"), cancellable = true)
	private void commonground$blockNewer(LevelStorageSource.LevelStorageAccess worldAccess, LevelSummary summary, Dynamic<?> levelDataTag, Runnable onCancel, CallbackInfo ci) {
		if (!CommonGroundConfig.get().blockNewerVersions || !SharedPaths.isSharedId(worldAccess.getLevelId())
				|| !summary.isCompatible() || !summary.isDowngrade()) {
			return; // incompatible worlds are already refused by vanilla
		}
		CommonGround.debug("Blocked {}: saved on {}, this is {}", worldAccess.getLevelId(), summary.getWorldVersionName().getString(), SharedConstants.getCurrentVersion().name());
		ci.cancel();
		worldAccess.safeClose();
		minecraft.gui.setScreen(new AlertScreen(onCancel,
				Component.translatable("commonground.newer.title").withColor(0xFFFF5555),
				Component.translatable("commonground.newer.message", summary.getWorldVersionName(), SharedConstants.getCurrentVersion().name())));
	}
}
