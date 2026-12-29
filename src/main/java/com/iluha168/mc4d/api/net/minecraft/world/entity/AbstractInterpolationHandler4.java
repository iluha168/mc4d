package com.iluha168.mc4d.api.net.minecraft.world.entity;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.AbstractInterpolationHandler;
import net.minecraft.world.entity.PositionPath;

/**
 * Implemented by {@link AbstractInterpolationHandler}.
 */
public interface AbstractInterpolationHandler4 extends InterpolationHandler4 {
	default void startInterpolating(PositionPath position, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }

	default void interpolateTo(PositionPath position, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
}
