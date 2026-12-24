package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.debug;

import com.iluha168.mc4d.MC4DClient;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.extract.LevelExtractor4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
class EntityHitboxDebugRendererMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	// TODO I would @Overwrite this, but not necessary until 4D renderer
	@Redirect(method = "emitGizmos", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;isEntityVisible(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDFJ)Z"
	))
	boolean emitGizmos(LevelExtractor levelExtractor, Entity entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks, long chunkFadeDuration) {
		return ((LevelExtractor4) levelExtractor).isEntityVisible(entity, frustum, camX, camY, camZ, MC4DClient.cameraW(), partialTicks, chunkFadeDuration);
	}

	@Definition(id = "currentPosition", local = @Local(type = Vec3.class, name = "currentPosition"))
	@Expression("currentPosition = ?")
	@Inject(method = "showHitboxes", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER), cancellable = true)
	void showHitboxes_cull(Entity entity, float partialTicks, boolean isServerEntity, CallbackInfo ci, @Local(name = "currentPosition") Vec3 currentPosition) {
		final double cameraW = ((Vec4) this.minecraft.gameRenderer.mainCamera().position()).w;
		final double relativeW = ((Vec4) currentPosition).w - cameraW;
		if (Math.abs(relativeW) > entity.getBbWidth() * 0.5) {
			// Do not show the hitbox when the entity is outside camera's 3D slice.
			// Debug entity renderer does not affect this! We want to show hitboxes that players can actually hit!
			ci.cancel();
		}
	}
	@ModifyConstant(method = "showHitboxes", constant = @Constant(intValue = CommonColors.BLUE))
	int showHitboxes_arrow(int argb, @Local(name = "viewVector") Vec3 viewVector) {
		// Color the look-direction arrow to show how far ana/kata the entity looks.
		final float dw = (float) ((Vec4) viewVector).w;
		return dw > 0
			? ARGB.srgbLerp(dw, argb, MC4DClient.COLOR_ANA)
			: ARGB.srgbLerp(-dw, argb, MC4DClient.COLOR_KATA);
	}
}
