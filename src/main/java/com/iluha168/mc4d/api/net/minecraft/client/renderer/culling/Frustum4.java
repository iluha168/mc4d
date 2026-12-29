package com.iluha168.mc4d.api.net.minecraft.client.renderer.culling;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by {@link net.minecraft.client.renderer.culling.Frustum}.
 */
public interface Frustum4 {
	default void prepare(double camX, double camY, double camZ, double camW) { throw Err4.unimplemented(); }

	default int cubeInFrustum(
		double minX, double minY, double minZ, double minW,
		double maxX, double maxY, double maxZ, double maxW
	) { throw Err4.unimplemented(); }

	default boolean pointInFrustum(double x, double y, double z, double minW, double maxW) { throw Err4.unimplemented(); }

	default double getCamW() { throw Err4.unimplemented(); }
}
