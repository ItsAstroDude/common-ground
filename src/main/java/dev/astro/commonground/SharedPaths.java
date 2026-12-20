package dev.astro.commonground;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FileUtil;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Shared worlds live in the instance's world list under the level ID {@code shared@<folder>}.
 * Vanilla resolves every world folder through {@code LevelStorageSource.getLevelPath}, so mapping
 * that one ID to the shared folder makes open, delete, edit, backup and recreate work unchanged.
 */
public final class SharedPaths {
	public static final String PREFIX = "shared@";
	private static final Path INSTANCE_SAVES = FabricLoader.getInstance().getGameDir().resolve("saves").toAbsolutePath().normalize();

	private SharedPaths() {
	}

	public static Path savesDir() {
		return CommonGroundConfig.get().savesDir();
	}

	/** Shared-world backups sit next to the shared saves folder, visible from every instance. */
	public static Path backupsDir() {
		Path saves = savesDir();
		Path parent = saves.getParent();
		return (parent != null ? parent : saves).resolve("backups");
	}

	/** Off when the shared folder is this instance's own saves folder: every world would show twice. */
	public static boolean enabled() {
		return !savesDir().equals(INSTANCE_SAVES);
	}

	/** Only the instance's own world list gets the shared worlds, not other LevelStorageSources. */
	public static boolean isInstanceSource(Path baseDir) {
		return enabled() && baseDir.toAbsolutePath().normalize().equals(INSTANCE_SAVES);
	}

	public static boolean isSharedId(String levelId) {
		return levelId.startsWith(PREFIX);
	}

	public static boolean isInShared(Path worldDir) {
		Path parent = worldDir.toAbsolutePath().normalize().getParent();
		return parent != null && enabled() && parent.equals(savesDir());
	}

	/** {@code shared@X} → {@code <shared>/X}; null for any other ID or a name that would leave the folder. */
	public static @Nullable Path pathOf(String levelId) {
		if (!isSharedId(levelId)) {
			return null;
		}
		String name = levelId.substring(PREFIX.length());
		if (name.isEmpty() || name.equals(".") || name.equals("..") || name.indexOf('/') >= 0 || name.indexOf('\\') >= 0) {
			return null;
		}
		return savesDir().resolve(name);
	}

	public static List<LevelStorageSource.LevelDirectory> candidates() {
		Path dir = savesDir();
		try {
			Files.createDirectories(dir);
			try (Stream<Path> paths = Files.list(dir)) {
				return paths.filter(Files::isDirectory)
						.filter(p -> !p.getFileName().toString().startsWith(".")) // skips half-finished .partial copies
						.map(LevelStorageSource.LevelDirectory::new)
						.filter(d -> Files.isRegularFile(d.dataFile()) || Files.isRegularFile(d.oldDataFile()))
						.toList();
			}
		} catch (IOException e) {
			CommonGround.LOGGER.warn("[CommonGround] Could not list shared saves folder {}", dir, e);
			return List.of();
		}
	}

	/** A free folder name in the shared folder, picked the way vanilla picks one in saves/. */
	public static String availableName(String name) {
		Path dir = savesDir();
		String trimmed = name.trim();
		try {
			Files.createDirectories(dir);
			try {
				return FileUtil.findAvailableName(dir, trimmed.isEmpty() ? "World" : trimmed, "");
			} catch (Exception e) {
				return FileUtil.findAvailableName(dir, "World", "");
			}
		} catch (IOException e) {
			throw new LevelStorageException(Component.literal("Could not create shared world folder"), e);
		}
	}
}
