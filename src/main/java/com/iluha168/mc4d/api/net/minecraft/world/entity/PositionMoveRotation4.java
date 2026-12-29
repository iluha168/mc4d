package com.iluha168.mc4d.api.net.minecraft.world.entity;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link PositionMoveRotation}.
 */
public interface PositionMoveRotation4 {
	default float wRot() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setWRot(float wRot) { throw Err4.unimplemented(); }

	default float vRot() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setVRot(float vRot) { throw Err4.unimplemented(); }

	default PositionMoveRotation withRotation(float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }


	static PositionMoveRotation from(Vec3 position, Vec3 deltaMovement, float yRot, float xRot, float wRot, float vRot) {
		final PositionMoveRotation destination = new PositionMoveRotation(position, deltaMovement, yRot, xRot);
		destination.setWRot(wRot);
		destination.setVRot(vRot);
		return destination;
	}
}
