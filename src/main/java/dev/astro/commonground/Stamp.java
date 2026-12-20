package dev.astro.commonground;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * {@code commonground.json} inside a shared world: the Minecraft version and the content mods
 * (mods with entries in the block, item, entity, biome or dimension registries) it last saved with.
 */
public record Stamp(String minecraft, Map<String, String> mods) {
	public static final String FILE = "commonground.json";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public record Mod(String id, String version) {
	}

	public Stamp {
		mods = new TreeMap<>(mods == null ? Map.of() : mods);
	}

	/** Mods the world was saved with that {@code isLoaded} says this instance lacks. */
	public List<Mod> missing(Predicate<String> isLoaded) {
		return mods.entrySet().stream()
				.filter(e -> !isLoaded.test(e.getKey()))
				.map(e -> new Mod(e.getKey(), e.getValue()))
				.toList();
	}

	public void write(Path worldDir) throws IOException {
		Path tmp = worldDir.resolve(FILE + ".tmp");
		Files.writeString(tmp, GSON.toJson(this));
		Files.move(tmp, worldDir.resolve(FILE), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
	}

	/** Null when there is no stamp yet or it cannot be read: the world then opens as usual. */
	public static @Nullable Stamp read(Path worldDir) {
		Path file = worldDir.resolve(FILE);
		if (!Files.isRegularFile(file)) {
			return null;
		}
		try {
			Stamp stamp = GSON.fromJson(Files.readString(file), Stamp.class);
			return stamp != null && stamp.minecraft() != null ? stamp : null;
		} catch (IOException | RuntimeException e) {
			CommonGround.LOGGER.warn("[CommonGround] Unreadable stamp {}, ignoring it", file, e);
			return null;
		}
	}
}
