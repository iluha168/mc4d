package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.entity.AbstractInterpolationHandler4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.entity.AbstractInterpolationHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractInterpolationHandler.class)
abstract class AbstractInterpolationHandlerMixin implements AbstractInterpolationHandler4, InterpolationHandler {
	@Shadow
	@Final
	protected Entity entity;

	@Shadow
	protected int interpolationSteps;

	@Shadow
	@Final
	protected PositionAndRotation.Mutable lastPositionAndRotation;

	@Shadow
	protected abstract PositionAndRotation.Mutable interpolationData();

	@Shadow
	private void setLastPositionAndRotation() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Overwrite
	@Deprecated
	public boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, boolean hasRotation) {
		throw Err4.rotation("InterpolationHandler4#interpolateTo");
	}
	@Override
	public boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, float wRot, float vRot, boolean hasRotation) {
		final PositionAndRotation current = this.hasActiveInterpolation() ? this.interpolationData() : this.entity.storePositionAndRotation();
		this.interpolateTo(
			position != null ? position : PositionPath.of(current.position()),
			hasRotation ? yRot : current.yRot(),
			hasRotation ? xRot : current.xRot(),
			hasRotation ? wRot : current.wRot(),
			hasRotation ? vRot : current.vRot()
		);
		return true;
	}

	@Overwrite
	@Deprecated
	protected void interpolateTo(PositionPath position, float yRot, float xRot) {
		throw Err4.rotation("AbstractInterpolationHandler4#interpolateTo");
	}
	@Override
	public void interpolateTo(PositionPath position, float yRot, float xRot, float wRot, float vRot) {
		if (this.interpolationSteps == 0) {
			this.entity.snapTo(position.endPosition(), yRot, xRot, wRot, vRot);
			this.cancel();
		} else if (!this.hasActiveInterpolation() || !this.interpolationData().is(position.endPosition(), yRot, xRot, wRot, vRot)) {
			this.startInterpolating(position, yRot, xRot, wRot, vRot);
			this.setLastPositionAndRotation();
			this.entity.onInterpolationStart(this);
		}
	}

	@Redirect(method = "adjustInterpolationTargetFromDeltas", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/PositionAndRotation$Mutable;addRotation(FF)V"
	))
	void adjustInterpolationTargetFromDeltas(PositionAndRotation.Mutable interpolationData, float yRot, float xRot) {
		float deltaWRotSinceLastInterpolation = this.entity.getWRot() - this.lastPositionAndRotation.wRot();
		float deltaVRotSinceLastInterpolation = this.entity.getVRot() - this.lastPositionAndRotation.vRot();
		interpolationData.addRotation(
			yRot, xRot, deltaWRotSinceLastInterpolation, deltaVRotSinceLastInterpolation
		);
	}

	@Redirect(method = "setLastPositionAndRotation", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/PositionAndRotation$Mutable;set(Lnet/minecraft/world/phys/Vec3;FF)V"
	))
	void setLastPositionAndRotation(PositionAndRotation.Mutable last, Vec3 position, float yRot, float xRot) {
		last.set(position, yRot, xRot, this.entity.getWRot(), this.entity.getVRot());
	}
}
