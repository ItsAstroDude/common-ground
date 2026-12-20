package dev.astro.commonground.ui;

import dev.astro.commonground.Stamp;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.stream.Collectors;

/** Lists the content mods a shared world was saved with that this instance lacks. */
public class MissingModsScreen extends ConfirmScreen {
	public MissingModsScreen(String worldName, List<Stamp.Mod> missing, BooleanConsumer backupAndOpen) {
		super(backupAndOpen,
				Component.translatable("commonground.missing.title"),
				Component.translatable("commonground.missing.message", worldName,
						missing.stream().map(m -> "• " + m.id() + " " + m.version()).collect(Collectors.joining("\n"))),
				Component.translatable("commonground.missing.open"),
				CommonComponents.GUI_CANCEL);
	}
}
