package com.iluha168.mc4d.mixin.net.minecraft.client.gui;

import com.iluha168.mc4d.MC4DClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
class HudMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	@Final
	private static Identifier CROSSHAIR_SPRITE;

	@Inject(method = "extractCrosshair", at = @At(
		value = "INVOKE",
		// Right before the 3d_crosshair check, second crosshair stays out of this.
		target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled(Lnet/minecraft/resources/ResourceKey;)Z"
	))
	void extractCrosshair(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.minecraft.debugEntries.isOverlayVisible()) {
			return;
		}
		//noinspection DataFlowIssue
		final float wRot = this.minecraft.player.getWRot();
		final float vRot = Mth.wrapDegrees(this.minecraft.player.getVRot());

		int size = 15; // This line is from vanilla. No idea why it is not static.

		// Make more apparent when the player changes it.
		final boolean interest = MC4DClient.keyMouseAlternativeLook.isDown();
		if (interest) size *= 3;
		final int color = ARGB.srgbLerp(
			Math.abs(wRot) / 90.0F, // Transparent closer to center
			interest
				? CommonColors.WHITE // Opaque when modifying
				: ARGB.transparent(CommonColors.WHITE),
			wRot > 0 ? MC4DClient.COLOR_ANA : MC4DClient.COLOR_KATA
		);

		graphics.pose().pushMatrix();
		graphics.pose().translate(
			graphics.guiWidth() * (vRot / 360.0F + 0.5F) - size / 2.0F,
			graphics.guiHeight() * (wRot / 180.0F + 0.5F) - size / 2.0F
		);
		graphics.blitSprite(GuiPipeline.TEXTURED, CROSSHAIR_SPRITE, 0, 0, size, size, color);
		graphics.pose().popMatrix();
	}
}
