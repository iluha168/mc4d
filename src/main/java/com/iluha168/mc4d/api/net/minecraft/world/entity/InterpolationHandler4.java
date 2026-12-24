package com.iluha168.mc4d.api.net.minecraft.world.entity;

import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link InterpolationHandler}.
 */
public interface InterpolationHandler4 {
	boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, float wRot, float vRot, boolean hasRotation);
}
