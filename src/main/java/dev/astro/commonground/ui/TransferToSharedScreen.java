package dev.astro.commonground.ui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Copy / Move / Cancel. Reuses vanilla's ConfirmScreen layout; Esc counts as Cancel. */
public class TransferToSharedScreen extends ConfirmScreen {
	public enum Choice { COPY, MOVE, CANCEL }

	private final Consumer<Choice> onChoice;

	public TransferToSharedScreen(String worldName, Consumer<Choice> onChoice) {
		super(ok -> onChoice.accept(Choice.CANCEL),
				Component.translatable("commonground.transfer.title"),
				Component.translatable("commonground.transfer.question", worldName));
		this.onChoice = onChoice;
	}

	@Override
	protected void addButtons(LinearLayout buttonLayout) {
		this.yesButton = buttonLayout.addChild(Button.builder(Component.translatable("commonground.transfer.copy"), b -> onChoice.accept(Choice.COPY))
				.tooltip(Tooltip.create(Component.translatable("commonground.transfer.copy.tooltip")))
				.build());
		buttonLayout.addChild(Button.builder(Component.translatable("commonground.transfer.move"), b -> onChoice.accept(Choice.MOVE))
				.tooltip(Tooltip.create(Component.translatable("commonground.transfer.move.tooltip")))
				.build());
		this.noButton = buttonLayout.addChild(Button.builder(CommonComponents.GUI_CANCEL, b -> onChoice.accept(Choice.CANCEL)).build());
	}
}
