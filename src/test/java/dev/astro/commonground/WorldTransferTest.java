package dev.astro.commonground;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WorldTransferTest {
	@TempDir Path tmp;

	private Path world() throws IOException {
		Path w = tmp.resolve("instance/My World");
		Files.createDirectories(w.resolve("region"));
		Files.writeString(w.resolve("level.dat"), "data");
		Files.write(w.resolve("region/r.0.0.mca"), new byte[200_000]);
		Files.writeString(w.resolve("session.lock"), "lock");
		return w;
	}

	@Test
	void copiesEverythingButTheLock() throws IOException {
		Path src = world();
		Path shared = tmp.resolve("shared");
		Path target = WorldTransfer.copyVerified(src, shared, "My World");
		assertEquals("data", Files.readString(target.resolve("level.dat")));
		assertEquals(200_000, Files.size(target.resolve("region/r.0.0.mca")));
		assertFalse(Files.exists(target.resolve("session.lock")));
		assertFalse(Files.exists(shared.resolve(".My World.partial")));
		assertTrue(Files.exists(src.resolve("level.dat")), "copy must not touch the source");
	}

	@Test
	void neverOverwrites() throws IOException {
		Path src = world();
		Path shared = tmp.resolve("shared");
		Files.createDirectories(shared.resolve("My World"));
		Files.writeString(shared.resolve("My World/level.dat"), "theirs");
		assertThrows(FileAlreadyExistsException.class, () -> WorldTransfer.copyVerified(src, shared, "My World"));
		assertEquals("theirs", Files.readString(shared.resolve("My World/level.dat")));
	}

	@Test
	void verifyCatchesACorruptCopy() throws IOException {
		Path src = world();
		Path dst = tmp.resolve("copy");
		WorldTransfer.copyTree(src, dst);
		WorldTransfer.verify(src, dst);
		Files.writeString(dst.resolve("level.dat"), "date"); // same size, different bytes
		assertThrows(IOException.class, () -> WorldTransfer.verify(src, dst));
		Files.delete(dst.resolve("region/r.0.0.mca"));
		assertThrows(IOException.class, () -> WorldTransfer.verify(src, dst));
	}
}
