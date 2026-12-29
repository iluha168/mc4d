package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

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
		this.interpolationData.set(position.endPosition(), yRot, xRot, wRot, vRot);
		this.interpolationData.remainingSteps = this.interpolationSteps;
	}

	@Redirect(method = "doInterpolate", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setRot(FF)V"
	))
	void doInterpolate(Entity entity, float yRot, float xRot, @Local(name = "alpha") double alpha) {
		entity.setRot(
			yRot, xRot,
			(float) Mth.lerp(alpha, entity.getWRot(), this.interpolationData.wRot()),
			(float) Mth.rotLerp(alpha, entity.getVRot(), this.interpolationData.vRot())
		);
	}
}
