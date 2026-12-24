package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.core.PositionAndRotation4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LinearInterpolationHandler.class)
abstract class LinearInterpolationHandlerMixin extends AbstractInterpolationHandlerMixin {
	@Shadow
	@Final
	private LinearInterpolationHandler.InterpolationData interpolationData;

	@Overwrite
	@Deprecated
	protected void startInterpolating(PositionPath position, float yRot, float xRot) {
		throw Err4.rotation("AbstractInterpolationHandler4#startInterpolating");
	}
	@Override
	public void startInterpolating(PositionPath position, float yRot, float xRot, float wRot, float vRot) {
		((PositionAndRotation4.Mutable) this.interpolationData).set(position.endPosition(), yRot, xRot, wRot, vRot);
		this.interpolationData.remainingSteps = this.interpolationSteps;
	}

	@Redirect(method = "doInterpolate", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setRot(FF)V"
	))
	void doInterpolate(Entity entity, float yRot, float xRot, @Local(name = "alpha") double alpha) {
		final Entity4 entity4 = (Entity4) entity;
		final PositionAndRotation4 interpolationData = (PositionAndRotation4) this.interpolationData;
		entity4.setRot(
			yRot, xRot,
			(float) Mth.lerp(alpha, entity4.getWRot(), interpolationData.wRot()),
			(float) Mth.rotLerp(alpha, entity4.getVRot(), interpolationData.vRot())
		);
	}
}
