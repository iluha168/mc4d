package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.core.PositionAndRotation4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.SteppedInterpolationHandler4;
import com.iluha168.mc4d.mixin.net.minecraft.core.PositionAndRotationMixin;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.PositionStep;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

@Mixin(SteppedInterpolationHandler.class)
abstract class SteppedInterpolationHandlerMixin extends AbstractInterpolationHandlerMixin implements SteppedInterpolationHandler4 {
	@Shadow
	@Final
	private SteppedInterpolationHandler.InterpolationData interpolationData;

	@Shadow
	public abstract boolean hasActiveInterpolation();

	@Overwrite
	@Deprecated
	protected void startInterpolating(PositionPath position, float yRot, float xRot) {
		throw Err4.rotation("AbstractInterpolationHandler4#startInterpolating");
	}
	@Override
	public void startInterpolating(PositionPath position, float yRot, float xRot, float wRot, float vRot) {
		final SteppedInterpolationHandler4.InterpolationData interpolationData = (SteppedInterpolationHandler4.InterpolationData) this.interpolationData;
		if (!this.hasActiveInterpolation()) {
			Entity4 entity = (Entity4) this.entity;
			interpolationData.setStartingPoint(this.entity.position(), this.entity.getYRot(), this.entity.getXRot(), entity.getWRot(), entity.getVRot());
		}

		Vec3 endPosition = position.endPosition();
		if (Objects.equals(endPosition, this.interpolationData.position())) {
			interpolationData.addStep(endPosition, yRot, xRot, wRot, vRot, this.interpolationSteps);
		} else {
			interpolationData.addSteps(position, yRot, xRot, wRot, vRot, this.interpolationSteps);
		}

		interpolationData.set(endPosition, yRot, xRot, wRot, vRot);
	}

	@Redirect(method = "doInterpolate", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setRot(FF)V"
	))
	void doInterpolate(Entity entity, float yRot, float xRot, @Local(name = "target") PositionAndRotation target) {
		final PositionAndRotation4 target4 = (PositionAndRotation4) target;
		((Entity4) entity).setRot(yRot, xRot, target4.wRot(), target4.vRot());
	}

	@Mixin(SteppedInterpolationHandler.InterpolationData.class)
	abstract static class InterpolationDataMixin extends PositionAndRotationMixin.MutableMixin implements SteppedInterpolationHandler4.InterpolationData {
		@Shadow
		@Final
		private LinkedList<SteppedInterpolationHandler.Step> remainingSteps;

		@Shadow
		@Final
		private PositionAndRotation.Mutable lastStepPosRot;

		@Shadow
		private float currentStepTicks;

		@Shadow
		private float remainingTicks;

		@Shadow
		private static int getInterpolationTicks(List<PositionStep> steps) {
			throw new UnsupportedOperationException("Implemented via mixin");
		}

		@SuppressWarnings({"RedundantMethodOverride", "deprecation"})
		@Overwrite
		@Deprecated
		public void addRotation(float yRot, float xRot) {
			throw Err4.rotation("PositionAndRotation4.Mutable#addRotation");
		}
		@Override
		public void addRotation(float yRot, float xRot, float wRot, float vRot) {
			super.addRotation(yRot, xRot, wRot, vRot);
			for (final SteppedInterpolationHandler.Step step : this.remainingSteps) {
				((PositionAndRotation4.Mutable) step).addRotation(yRot, xRot, wRot, vRot);
			}
			((PositionAndRotation4.Mutable) this.lastStepPosRot).addRotation(yRot, xRot, wRot, vRot);
		}

		@Overwrite
		@Deprecated
		private void setStartingPoint(Vec3 position, float yRot, float xRot) {
			throw Err4.rotation("SteppedInterpolationHandler4.InterpolationData#setStartingPoint");
		}
		@Override
		public void setStartingPoint(@NonNull Vec3 position, float yRot, float xRot, float wRot, float vRot) {
			((PositionAndRotation4.Mutable) this.lastStepPosRot).set(position, yRot, xRot, wRot, vRot);
			this.currentStepTicks = 1.0F;
		}

		@Overwrite
		@Deprecated
		private void addStep(Vec3 position, float yRot, float xRot, int interpolationSteps) {
			throw Err4.rotation("SteppedInterpolationHandler4.InterpolationData#addStep");
		}
		@Override
		public void addStep(@NonNull Vec3 position, float yRot, float xRot, float wRot, float vRot, int interpolationSteps) {
			this.remainingSteps.add(SteppedInterpolationHandler4.Step.of(position, yRot, xRot, wRot, vRot, interpolationSteps));
			this.remainingTicks += interpolationSteps;
		}

		@Overwrite
		@Deprecated
		private void addSteps(PositionPath position, float yRot, float xRot, int interpolationSteps) {
			throw Err4.rotation("SteppedInterpolationHandler4.InterpolationData#addSteps");
		}
		@Override
		public void addSteps(@NonNull PositionPath position, float yRot, float xRot, float wRot, float vRot, int interpolationSteps) {
			switch (position) {
				case PositionPath.Linear(Vec3 pos):
					this.addStep(pos, yRot, xRot, wRot, vRot, interpolationSteps);
					break;
				case PositionPath.Stepped(_, List<PositionStep> steps): {
					if (yRot == this.yRot() && xRot == this.xRot() && wRot == this.wRot() && vRot == this.vRot()) {
						for (PositionStep step : steps) {
							this.addStep(step.position(), yRot, xRot, wRot, vRot, step.tickOffset());
						}

						return;
					}

					int totalInterpolationTicks = getInterpolationTicks(steps);
					int offset = 0;

					for (PositionStep step : steps) {
						offset += step.tickOffset();
						float a = (float)offset / totalInterpolationTicks;
						this.addStep(
							step.position(),
							Mth.rotLerp(a, this.yRot(), yRot),
							Mth.lerp(a, this.xRot(), xRot),
							Mth.lerp(a, this.wRot(), wRot),
							Mth.rotLerp(a, this.vRot(), vRot),
							step.tickOffset()
						);
					}
					break;
				}
				default:
					throw new MatchException(null, null);
			}
		}

		@Redirect(method = "getNewPositionAndRotation", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/PositionAndRotation;of(Lnet/minecraft/world/phys/Vec3;FF)Lnet/minecraft/core/PositionAndRotation;"
		))
		PositionAndRotation getNewPositionAndRotation_of(
			Vec3 position, float yRot, float xRot,
			@Local(name = "a") float a,
			@Local(name = "step") SteppedInterpolationHandler.Step step
		) {
			final PositionAndRotation4 from = (PositionAndRotation4) this.lastStepPosRot;
			final PositionAndRotation4 to = (PositionAndRotation4) step;
			return PositionAndRotation4.of(
				position, yRot, xRot,
				Mth.lerp(a, from.wRot(), to.wRot()),
				Mth.rotLerp(a, from.vRot(), to.vRot())
			);
		}
		@Redirect(method = "getNewPositionAndRotation", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/PositionAndRotation$Mutable;set(Lnet/minecraft/world/phys/Vec3;FF)V"
		))
		void getNewPositionAndRotation_set(
			PositionAndRotation.Mutable lastStepPosRot, Vec3 position, float yRot, float xRot,
			@Local(name = "step") SteppedInterpolationHandler.Step step
		) {
			final PositionAndRotation4 step4 = (PositionAndRotation4) step;
			((PositionAndRotation4.Mutable) lastStepPosRot).set(position, yRot, xRot, step4.wRot(), step4.vRot());
		}
	}

	@Mixin(SteppedInterpolationHandler.Step.class)
	abstract static class StepMixin implements SteppedInterpolationHandler4.Step {
		@Redirect(method = "<init>", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/SteppedInterpolationHandler$Step;set(Lnet/minecraft/world/phys/Vec3;FF)V"
		))
		void init(SteppedInterpolationHandler.Step instance, Vec3 position, float yRot, float xRot) {
			((PositionAndRotation4.Mutable) instance).set(position, yRot, xRot, Float.NaN, Float.NaN); // Set later, trust
		}
	}
}
