package com.iluha168.mc4d.api.net.minecraft.client.particle;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by {@link net.minecraft.client.particle.BaseAshSmokeParticle}.
 */
public interface BaseAshSmokeParticle4 extends Particle4 {
	default void init_finish(
		double w,
		float dirX, float dirY, float dirZ, float dirW,
		double xa, double ya, double za, double wa
	) { throw Err4.unimplemented(); }
}
