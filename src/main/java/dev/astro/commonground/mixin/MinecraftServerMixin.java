package dev.astro.commonground.mixin;

import dev.astro.commonground.CommonGround;
import dev.astro.commonground.SharedPaths;
import dev.astro.commonground.Stamp;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/** Every save of a shared world refreshes its stamp. */
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {
	@Shadow @Final protected LevelStorageSource.LevelStorageAccess storageSource;
	@Unique private @Nullable Stamp commonground$stamp; // registries don't change while the server runs

	@Inject(method = "saveAllChunks", at = @At("RETURN"))
	private void commonground$writeStamp(boolean silent, boolean flush, boolean force, CallbackInfoReturnable<Boolean> cir) {
		Path worldDir = storageSource.getLevelDirectory().path();
		if (!SharedPaths.isInShared(worldDir)) {
			return;
		}
		try {
			if (commonground$stamp == null) {
				commonground$stamp = commonground$build();
			}
			commonground$stamp.write(worldDir);
			CommonGround.debug("Wrote stamp to {}: {}", worldDir.getFileName(), commonground$stamp.mods().keySet());
		} catch (Exception e) {
			CommonGround.LOGGER.warn("[CommonGround] Could not write stamp for {}", worldDir, e);
		}
	}

	@Unique
	private Stamp commonground$build() {
		MinecraftServer server = (MinecraftServer) (Object) this;
		Set<String> namespaces = new TreeSet<>();
		Stream.of(BuiltInRegistries.BLOCK.keySet(), BuiltInRegistries.ITEM.keySet(), BuiltInRegistries.ENTITY_TYPE.keySet(),
						server.registryAccess().lookupOrThrow(Registries.BIOME).keySet(),
						server.registryAccess().lookupOrThrow(Registries.LEVEL_STEM).keySet())
				.flatMap(Set::stream)
				.map(Identifier::getNamespace)
				.forEach(namespaces::add);
		namespaces.remove("minecraft");
		Map<String, String> mods = new HashMap<>();
		for (String namespace : namespaces) {
			FabricLoader.getInstance().getModContainer(namespace).ifPresentOrElse(
					mod -> mods.put(mod.getMetadata().getId(), mod.getMetadata().getVersion().getFriendlyString()),
					() -> CommonGround.debug("Namespace '{}' is not a mod ID (datapack?), not stamped", namespace));
		}
		return new Stamp(SharedConstants.getCurrentVersion().name(), mods);
	}
}
