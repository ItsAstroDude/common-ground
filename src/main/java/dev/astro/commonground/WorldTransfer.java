package dev.astro.commonground;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Stream;

/** Copy a world folder, check every byte arrived, and only then make it visible. No Minecraft classes. */
public final class WorldTransfer {
	private static final String LOCK = "session.lock";

	private WorldTransfer() {
	}

	/**
	 * Copies {@code source} to {@code destParent/name} through a hidden {@code .name.partial} folder,
	 * verifies size and SHA-256 of every file, then renames it into place. Never overwrites.
	 */
	public static Path copyVerified(Path source, Path destParent, String name) throws IOException {
		Path target = destParent.resolve(name);
		if (Files.exists(target)) {
			throw new FileAlreadyExistsException(target.toString());
		}
		Files.createDirectories(destParent);
		Path partial = destParent.resolve("." + name + ".partial");
		deleteTree(partial);
		try {
			copyTree(source, partial);
			verify(source, partial);
			Files.move(partial, target, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException | RuntimeException e) {
			deleteTree(partial);
			throw e;
		}
		return target;
	}

	static void copyTree(Path src, Path dst) throws IOException {
		Files.walkFileTree(src, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
				Files.createDirectories(dst.resolve(src.relativize(dir).toString()));
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
				if (!isLock(src, file)) {
					Files.copy(file, dst.resolve(src.relativize(file).toString()), StandardCopyOption.COPY_ATTRIBUTES);
				}
				return FileVisitResult.CONTINUE;
			}
		});
	}

	/** Throws if any source file is missing from {@code dst} or differs in size or content. */
	static void verify(Path src, Path dst) throws IOException {
		Files.walkFileTree(src, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
				if (isLock(src, file)) {
					return FileVisitResult.CONTINUE;
				}
				String rel = src.relativize(file).toString();
				Path copy = dst.resolve(rel);
				if (!Files.isRegularFile(copy) || Files.size(copy) != attrs.size() || !Arrays.equals(sha256(file), sha256(copy))) {
					throw new IOException("Copy check failed for " + rel);
				}
				return FileVisitResult.CONTINUE;
			}
		});
	}

	private static boolean isLock(Path root, Path file) {
		return root.equals(file.getParent()) && file.getFileName().toString().equals(LOCK);
	}

	private static byte[] sha256(Path file) throws IOException {
		try (InputStream in = Files.newInputStream(file)) {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] buffer = new byte[1 << 16];
			for (int n; (n = in.read(buffer)) > 0; ) {
				digest.update(buffer, 0, n);
			}
			return digest.digest();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	static void deleteTree(Path root) throws IOException {
		if (!Files.exists(root)) {
			return;
		}
		try (Stream<Path> paths = Files.walk(root)) {
			for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) {
				Files.delete(p);
			}
		}
	}
}
