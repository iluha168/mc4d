package com.iluha168.mc4d.api.net.minecraft.core;

import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link PositionAndRotation}.
 */
public interface PositionAndRotation4 {
	float wRot();

	float vRot();

	boolean is(Vec3 position, float yRot, float xRot, float wRot, float vRot);

	static PositionAndRotation of(Vec3 position, float yRot, float xRot, float wRot, float vRot) {
		final PositionAndRotation.Immutable value = new PositionAndRotation.Immutable(position, yRot, xRot);
		final PositionAndRotation4.Immutable value4 = PositionAndRotation4.Immutable.as(value);
		value4.setWRot(wRot);
		value4.setVRot(vRot);
		return value;
	}

	/**
	 * Implemented by {@link PositionAndRotation.Immutable}.
	 */
	interface Immutable extends PositionAndRotation4 {
		static PositionAndRotation4.Immutable as(PositionAndRotation.Immutable value) {
			return (PositionAndRotation4.Immutable) (Object) value;
		}

		@ApiStatus.Internal
		void setWRot(float wRot);

		@ApiStatus.Internal
		void setVRot(float vRot);
	}

	/**
	 * Implemented by {@link PositionAndRotation.Mutable}.
	 */
	interface Mutable extends PositionAndRotation4 {
		void set(Vec3 position, float yRot, float xRot, float wRot, float vRot);

		void addRotation(float yRot, float xRot, float wRot, float vRot);
	}
}
