package com.iluha168.mc4d.api.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.core.PositionAndRotation4;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

/**
 * Implemented by {@link SteppedInterpolationHandler}.
 */
public interface SteppedInterpolationHandler4 {
	/**
	 * Implemented by {@link SteppedInterpolationHandler.InterpolationData}.
	 */
	interface InterpolationData extends PositionAndRotation4.Mutable {
		void setStartingPoint(@NonNull Vec3 position, float yRot, float xRot, float wRot, float vRot);

		void addStep(@NonNull Vec3 position, float yRot, float xRot, float wRot, float vRot, int interpolationSteps);

		void addSteps(@NonNull PositionPath position, float yRot, float xRot, float wRot, float vRot, int interpolationSteps);
	}

	/**
	 * Implemented by {@link SteppedInterpolationHandler.Step}.
	 */
	interface Step extends PositionAndRotation4.Mutable {
		static SteppedInterpolationHandler.Step of(@NonNull Vec3 position, float yRot, float xRot, float wRot, float vRot, int tickOffset) {
			final SteppedInterpolationHandler.Step step = new SteppedInterpolationHandler.Step(position, yRot, xRot, tickOffset);
			//noinspection DataFlowIssue
			((PositionAndRotation4.Mutable) step).set(position, yRot, xRot, wRot, vRot);
			return step;
		}
	}
}
