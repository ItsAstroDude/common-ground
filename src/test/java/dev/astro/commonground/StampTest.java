package dev.astro.commonground;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class StampTest {
	@TempDir Path world;

	@Test
	void roundTripsAndListsOnlyMissingMods() throws IOException {
		new Stamp("26.3", Map.of("create", "6.1.0", "biomesoplenty", "22.0.1")).write(world);
		assertFalse(Files.exists(world.resolve(Stamp.FILE + ".tmp")));
		Stamp read = Stamp.read(world);
		assertNotNull(read);
		assertEquals("26.3", read.minecraft());
		assertEquals(List.of(new Stamp.Mod("biomesoplenty", "22.0.1")), read.missing(Set.of("create")::contains));
		assertEquals(List.of(), read.missing(id -> true));
	}

	@Test
	void noOrBrokenStampMeansNoCheck() throws IOException {
		assertNull(Stamp.read(world));
		Files.writeString(world.resolve(Stamp.FILE), "{not json");
		assertNull(Stamp.read(world));
	}
}
