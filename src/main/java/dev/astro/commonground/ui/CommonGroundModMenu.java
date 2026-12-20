package dev.astro.commonground.ui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.astro.commonground.CommonGroundConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

public class CommonGroundModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
			return parent -> null;
		}
		return parent -> {
			CommonGroundConfig config = CommonGroundConfig.get();
			ConfigBuilder builder = ConfigBuilder.create()
					.setParentScreen(parent)
					.setTitle(Component.translatable("commonground.config.title"))
					.setSavingRunnable(CommonGroundConfig::save);
			ConfigEntryBuilder entries = builder.entryBuilder();
			ConfigCategory general = builder.getOrCreateCategory(Component.translatable("commonground.config.category"));
			general.addEntry(entries.startStrField(Component.translatable("commonground.config.sharedPath"), config.sharedPath)
					.setDefaultValue(CommonGroundConfig.defaultSharedPath())
					.setTooltip(Component.translatable("commonground.config.sharedPath.tooltip"))
					.setSaveConsumer(v -> config.sharedPath = v.isBlank() ? CommonGroundConfig.defaultSharedPath() : v.trim())
					.build());
			general.addEntry(entries.startBooleanToggle(Component.translatable("commonground.config.blockNewerVersions"), config.blockNewerVersions)
					.setDefaultValue(true)
					.setTooltip(Component.translatable("commonground.config.blockNewerVersions.tooltip"))
					.setSaveConsumer(v -> config.blockNewerVersions = v)
					.build());
			general.addEntry(entries.startBooleanToggle(Component.translatable("commonground.config.verboseLogging"), config.verboseLogging)
					.setDefaultValue(false)
					.setTooltip(Component.translatable("commonground.config.verboseLogging.tooltip"))
					.setSaveConsumer(v -> config.verboseLogging = v)
					.build());
			return builder.build();
		};
	}
}
