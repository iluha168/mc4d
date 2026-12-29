package com.iluha168.mc4d.api.net.minecraft.core;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link PositionAndRotation}.
 */
public interface PositionAndRotation4 {
	default float wRot() { throw Err4.unimplemented(); }

	default float vRot() { throw Err4.unimplemented(); }

	default boolean is(Vec3 position, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }

	static PositionAndRotation of(Vec3 position, float yRot, float xRot, float wRot, float vRot) {
		final PositionAndRotation.Immutable value = new PositionAndRotation.Immutable(position, yRot, xRot);
		value.setWRot(wRot);
		value.setVRot(vRot);
		return value;
	}

	/**
	 * Implemented by {@link PositionAndRotation.Immutable}.
	 */
	interface Immutable extends PositionAndRotation4 {
		@ApiStatus.Internal
		default void setWRot(float wRot) { throw Err4.unimplemented(); }

		@ApiStatus.Internal
		default void setVRot(float vRot) { throw Err4.unimplemented(); }
	}

	/**
	 * Implemented by {@link PositionAndRotation.Mutable}.
	 */
	interface Mutable extends PositionAndRotation4 {
		default void set(Vec3 position, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }

		default void addRotation(float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
	}
}
