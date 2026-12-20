package dev.astro.commonground.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.astro.commonground.SharedPaths;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Swaps the grey "shared@World (date)" line for a coloured "Shared · World (date)". */
@Mixin(WorldSelectionList.WorldListEntry.class)
abstract class WorldListEntryMixin {
	@ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/MutableComponent;withColor(I)Lnet/minecraft/network/chat/MutableComponent;", ordinal = 0))
	private MutableComponent commonground$sharedTag(MutableComponent original, @Local(argsOnly = true) LevelSummary summary) {
		if (!SharedPaths.isSharedId(summary.getLevelId())) {
			return original;
		}
		String rest = original.getString().substring(SharedPaths.PREFIX.length());
		return Component.translatable("commonground.tag.shared").withColor(0xFF55FFFF)
				.append(Component.literal(" · " + rest).withColor(-8355712));
	}
}
