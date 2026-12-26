package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.core.PositionAndRotation4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.SteppedInterpolationHandler4;
import com.iluha168.mc4d.mixin.net.minecraft.core.PositionAndRotationMixin;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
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

import java.util.List;
import java.util.Objects;

@Mixin(SteppedInterpolationHandler.class)
abstract class SteppedInterpolationHandlerMixin extends AbstractInterpolationHandlerMixin implements SteppedInterpolationHandler4 {
	@Shadow
	@Final
	private SteppedInterpolationHandler.InterpolationData interpolationData;

	@Shadow
	@Final
	private int updateInterval;

	@Shadow
	public abstract boolean hasActiveInterpolation();

	@Overwrite
	@Deprecated
	protected void startInterpolating(PositionPath position, float yRot, float xRot) {
		throw Err4.rotation("AbstractInterpolationHandler4#startInterpolating");
	}
	@Override
	public void startInterpolating(PositionPath position, float yRot, float xRot, float wRot, float vRot) {
		if (position instanceof PositionPath.Stepped stepped && stepped.startImmediately()) {
			this.cancel();
		}

		final SteppedInterpolationHandler4.InterpolationData interpolationData = (SteppedInterpolationHandler4.InterpolationData) this.interpolationData;
		if (!this.hasActiveInterpolation()) {
			Entity4 entity = (Entity4) this.entity;
			interpolationData.setStartingPoint(this.entity.position(), this.entity.getYRot(), this.entity.getXRot(), entity.getWRot(), entity.getVRot());
		}

		Vec3 endPosition = position.endPosition();
		if (Objects.equals(endPosition, this.interpolationData.position())) {
			interpolationData.addStep(endPosition, yRot, xRot, wRot, vRot, this.updateInterval);
		} else {
			interpolationData.addSteps(position, yRot, xRot, wRot, vRot, this.updateInterval);
		}

		interpolationData.set(endPosition, yRot, xRot, wRot, vRot);
		this.interpolationData.remainingTicks = this.interpolationSteps;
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
		private List<SteppedInterpolationHandler.Step> remainingSteps;

		@Shadow
		@Final
		private PositionAndRotation.Mutable currentStepPosRot;

		@Shadow
		private float totalWeight;

		@Shadow
		private static int getInterpolationTicks(List<PositionStep> steps) {
			throw new UnsupportedOperationException("Implemented via mixin");
		}

		@Definition(id = "set", method = "Lnet/minecraft/core/PositionAndRotation$Mutable;set(Lnet/minecraft/world/phys/Vec3;FF)V")
		@Definition(id = "lerp", method = "Lnet/minecraft/world/phys/Vec3;lerp(Lnet/minecraft/world/phys/Vec3;D)Lnet/minecraft/world/phys/Vec3;")
		@Expression("?.set(?.lerp(?, ?), ?, ?)")
		@Redirect(method = "advanceToNextStep", at = @At("MIXINEXTRAS:EXPRESSION"))
		void advanceToNextStep_partial(
			PositionAndRotation.Mutable currentStepPosRot, Vec3 position, float yRot, float xRot,
			@Local(name = "a") float a,
			@Local(name = "step") SteppedInterpolationHandler.Step step
		) {
			final PositionAndRotation4.Mutable currentStepPosRot4 = (PositionAndRotation4.Mutable) currentStepPosRot;
			final PositionAndRotation4 step4 = (PositionAndRotation4) step;
			currentStepPosRot4.set(
				position, yRot, xRot,
				Mth.lerp(a, currentStepPosRot4.wRot(), step4.wRot()),
				Mth.rotLerp(a, currentStepPosRot4.vRot(), step4.vRot())
			);
		}
		@Definition(id = "set", method = "Lnet/minecraft/core/PositionAndRotation$Mutable;set(Lnet/minecraft/world/phys/Vec3;FF)V")
		@Definition(id = "step", local = @Local(type = SteppedInterpolationHandler.Step.class, name = "step"))
		@Definition(id = "position", method = "Lnet/minecraft/world/entity/SteppedInterpolationHandler$Step;position()Lnet/minecraft/world/phys/Vec3;")
		@Expression("?.set(step.position(), ?, ?)")
		@Redirect(method = "advanceToNextStep", at = @At("MIXINEXTRAS:EXPRESSION"))
		void advanceToNextStep_complete(
			PositionAndRotation.Mutable currentStepPosRot, Vec3 position, float yRot, float xRot,
			@Local(name = "step") SteppedInterpolationHandler.Step step
		) {
			final PositionAndRotation4 step4 = (PositionAndRotation4) step;
			((PositionAndRotation4.Mutable) currentStepPosRot).set(position, yRot, xRot, step4.wRot(), step4.vRot());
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
			((PositionAndRotation4.Mutable) this.currentStepPosRot).addRotation(yRot, xRot, wRot, vRot);
		}

		@Overwrite
		@Deprecated
		private void setStartingPoint(Vec3 position, float yRot, float xRot) {
			throw Err4.rotation("SteppedInterpolationHandler4.InterpolationData#setStartingPoint");
		}
		@Override
		public void setStartingPoint(@NonNull Vec3 position, float yRot, float xRot, float wRot, float vRot) {
			((PositionAndRotation4.Mutable) this.currentStepPosRot).set(position, yRot, xRot, wRot, vRot);
		}

		@Overwrite
		@Deprecated
		private void addStep(Vec3 position, float yRot, float xRot, int weight) {
			throw Err4.rotation("SteppedInterpolationHandler4.InterpolationData#addStep");
		}
		@Override
		public void addStep(@NonNull Vec3 position, float yRot, float xRot, float wRot, float vRot, int weight) {
			this.remainingSteps.add(SteppedInterpolationHandler4.Step.of(position, yRot, xRot, wRot, vRot, weight));
			this.totalWeight += weight;
		}

		@Overwrite
		@Deprecated
		private void addSteps(PositionPath position, float yRot, float xRot, int weight) {
			throw Err4.rotation("SteppedInterpolationHandler4.InterpolationData#addSteps");
		}
		@Override
		public void addSteps(@NonNull PositionPath position, float yRot, float xRot, float wRot, float vRot, int weight) {
			switch (position) {
				case PositionPath.Linear(Vec3 pos):
					this.addStep(pos, yRot, xRot, wRot, vRot, weight);
					break;
				case PositionPath.Stepped(_, List<PositionStep> steps, _): {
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
