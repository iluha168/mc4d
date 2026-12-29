package com.iluha168.mc4d.api.net.minecraft.world.entity;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link InterpolationHandler}.
 */
public interface InterpolationHandler4 {
	default boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, float wRot, float vRot, boolean hasRotation) { throw Err4.unimplemented(); }
}
