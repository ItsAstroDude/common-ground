package dev.astro.commonground;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CommonGround implements ClientModInitializer {
	public static final String MOD_ID = "commonground";
	public static final Logger LOGGER = LoggerFactory.getLogger("CommonGround");

	/** Verbose line, only when the config toggle is on. Grep latest.log for {@code [CommonGround]}. */
	public static void debug(String message, Object... args) {
		if (CommonGroundConfig.get().verboseLogging) {
			LOGGER.info("[CommonGround] " + message, args);
		}
	}

	@Override
	public void onInitializeClient() {
		CommonGroundConfig config = CommonGroundConfig.get();
		LOGGER.info("[CommonGround] Shared saves folder: {}", config.savesDir());
		debug("Verbose logging on; blockNewerVersions={}", config.blockNewerVersions);
		if (Boolean.getBoolean("commonground.audit")) { // dev check: load every mixin target now, so a bad target fails at startup
			org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
			LOGGER.info("[CommonGround] Mixin audit passed");
		}
	}
}
