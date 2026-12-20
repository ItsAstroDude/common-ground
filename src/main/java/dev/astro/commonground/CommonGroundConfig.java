package dev.astro.commonground;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Plain JSON config at {@code config/commonground.json}. */
public class CommonGroundConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static CommonGroundConfig instance;

	/** Folder holding the shared worlds. Same default in every instance, so they share with no setup. */
	public String sharedPath = defaultSharedPath();
	/** Block opening a shared world last played on a newer Minecraft version (vanilla only warns). */
	public boolean blockNewerVersions = true;
	/** Extra {@code [CommonGround]} lines in latest.log. */
	public boolean verboseLogging = false;

	public static String defaultSharedPath() {
		String appData = System.getenv("APPDATA");
		Path root = appData != null ? Paths.get(appData) : Paths.get(System.getProperty("user.home"));
		return root.resolve("CommonGround").resolve("saves").toString();
	}

	public static CommonGroundConfig get() {
		if (instance == null) {
			load();
		}
		return instance;
	}

	/** The shared saves folder; its sibling {@code backups} holds shared-world backups. */
	public Path savesDir() {
		return Paths.get(sharedPath).toAbsolutePath().normalize();
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("commonground.json");
	}

	public static void load() {
		try {
			if (Files.exists(path())) {
				instance = GSON.fromJson(Files.readString(path()), CommonGroundConfig.class);
			}
		} catch (IOException | RuntimeException e) {
			CommonGround.LOGGER.warn("[CommonGround] Could not read commonground.json, using defaults", e);
		}
		if (instance == null) {
			instance = new CommonGroundConfig();
			save();
		}
		if (instance.sharedPath == null || instance.sharedPath.isBlank()) {
			instance.sharedPath = defaultSharedPath();
		}
	}

	public static void save() {
		try {
			Files.writeString(path(), GSON.toJson(get()));
		} catch (IOException e) {
			CommonGround.LOGGER.warn("[CommonGround] Could not write commonground.json", e);
		}
	}
}
