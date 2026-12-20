package dev.astro.commonground.mixin;

import dev.astro.commonground.SharedPaths;
import dev.astro.commonground.ui.SharedTransfer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** "To shared…" button to the right of the search box. */
@Mixin(SelectWorldScreen.class)
abstract class SelectWorldScreenMixin extends Screen {
	@Shadow protected @Nullable EditBox searchBox;
	@Shadow private @Nullable WorldSelectionList list;
	@Unique private @Nullable Button commonground$toShared;

	protected SelectWorldScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void commonground$addButton(CallbackInfo ci) {
		if (!SharedPaths.enabled() || list == null) {
			return;
		}
		WorldSelectionList worlds = list;
		commonground$toShared = addRenderableWidget(Button.builder(Component.translatable("commonground.button.toShared"),
						b -> worlds.getSelectedOpt().ifPresent(entry -> SharedTransfer.start(minecraft, this, worlds, entry.getLevelSummary())))
				.width(80)
				.build());
		commonground$place();
		commonground$update(worlds.getSelectedOpt().map(WorldSelectionList.WorldListEntry::getLevelSummary).orElse(null));
	}

	@Inject(method = "repositionElements", at = @At("TAIL"))
	private void commonground$reposition(CallbackInfo ci) {
		commonground$place();
	}

	@Inject(method = "updateButtonStatus", at = @At("TAIL"))
	private void commonground$updateStatus(@Nullable LevelSummary summary, CallbackInfo ci) {
		commonground$update(summary);
	}

	@Unique
	private void commonground$place() {
		if (commonground$toShared != null && searchBox != null) {
			commonground$toShared.setPosition(searchBox.getRight() + 4, searchBox.getY());
		}
	}

	@Unique
	private void commonground$update(@Nullable LevelSummary summary) {
		if (commonground$toShared != null) {
			commonground$toShared.active = summary != null && !SharedPaths.isSharedId(summary.getLevelId())
					&& !summary.isLocked() && summary.primaryActionActive();
		}
	}
}
