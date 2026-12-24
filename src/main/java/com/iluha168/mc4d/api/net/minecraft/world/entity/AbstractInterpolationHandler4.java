package com.iluha168.mc4d.api.net.minecraft.world.entity;

import net.minecraft.world.entity.AbstractInterpolationHandler;
import net.minecraft.world.entity.PositionPath;

/**
 * Implemented by {@link AbstractInterpolationHandler}.
 */
public interface AbstractInterpolationHandler4 extends InterpolationHandler4 {
	void startInterpolating(PositionPath position, float yRot, float xRot, float wRot, float vRot);

	void interpolateTo(PositionPath position, float yRot, float xRot, float wRot, float vRot);
}
