package dev.astro.commonground.ui;

import dev.astro.commonground.CommonGround;
import dev.astro.commonground.SharedPaths;
import dev.astro.commonground.WorldTransfer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;

import java.nio.file.Files;
import java.util.concurrent.CompletableFuture;

/** World select screen → shared folder, by copy or by move (copy, verify, then delete the original). */
public final class SharedTransfer {
	private SharedTransfer() {
	}

	public static void start(Minecraft mc, Screen parent, WorldSelectionList list, LevelSummary summary) {
		String levelId = summary.getLevelId();
		mc.gui.setScreen(new TransferToSharedScreen(summary.getLevelName(), choice -> {
			if (choice == TransferToSharedScreen.Choice.CANCEL) {
				mc.gui.setScreen(parent);
				return;
			}
			boolean move = choice == TransferToSharedScreen.Choice.MOVE;
			if (!Files.exists(SharedPaths.savesDir().resolve(levelId))) {
				run(mc, list, levelId, levelId, move);
				return;
			}
			// Never overwrite: offer a free name or nothing.
			String freeName = SharedPaths.availableName(levelId);
			mc.gui.setScreen(new ConfirmScreen(
					keepBoth -> {
						if (keepBoth) {
							run(mc, list, levelId, freeName, move);
						} else {
							mc.gui.setScreen(parent);
						}
					},
					Component.translatable("commonground.collision.title"),
					Component.translatable("commonground.collision.message", levelId, freeName),
					Component.translatable("commonground.collision.keepBoth", freeName),
					CommonComponents.GUI_CANCEL));
		}));
	}

	private static void run(Minecraft mc, WorldSelectionList list, String levelId, String targetName, boolean move) {
		mc.gui.setScreen(new GenericMessageScreen(Component.translatable(move ? "commonground.transfer.moving" : "commonground.transfer.copying")));
		CommonGround.debug("{} {} to shared folder as {}", move ? "Moving" : "Copying", levelId, targetName);
		CompletableFuture.runAsync(() -> {
			// Holding vanilla's session.lock: fails cleanly if the world is open in any instance.
			try (LevelStorageSource.LevelStorageAccess access = mc.getLevelSource().createAccess(levelId)) {
				WorldTransfer.copyVerified(access.getLevelDirectory().path(), SharedPaths.savesDir(), targetName);
				CommonGround.debug("Copy of {} verified", levelId);
				if (move) {
					access.deleteLevel();
					CommonGround.debug("Deleted original {}", levelId);
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}, Util.ioPool()).whenCompleteAsync((ignored, error) -> {
			if (error == null) {
				list.returnToScreen();
				return;
			}
			Throwable cause = error.getCause() != null && error.getCause().getCause() != null ? error.getCause().getCause() : error;
			CommonGround.LOGGER.error("[CommonGround] Could not {} world {} to the shared folder", move ? "move" : "copy", levelId, cause);
			mc.gui.setScreen(new AlertScreen(list::returnToScreen,
					Component.translatable("commonground.transfer.failed"),
					Component.literal(String.valueOf(cause.getMessage()))));
		}, mc);
	}
}
