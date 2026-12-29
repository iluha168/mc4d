package com.iluha168.mc4d.api.net.minecraft.client.particle;

import com.iluha168.mc4d.util.Err4;
import org.apache.logging.log4j.util.InternalApi;

/**
 * Implemented by {@link net.minecraft.client.particle.Particle}.
 */
public interface Particle4 {
	@InternalApi
	default void init_finish(double w) { throw Err4.unimplemented(); }
	@InternalApi
	default void init_finish(double w, double xa, double ya, double za, double wa) { throw Err4.unimplemented(); }

	default double wo() { throw Err4.unimplemented(); }
	default double w() { throw Err4.unimplemented(); }
	default double wd() { throw Err4.unimplemented(); }

	default void setParticleSpeed(double xd, double yd, double zd, double wd) { throw Err4.unimplemented(); }

	default void setPos(double x, double y, double z, double w) { throw Err4.unimplemented(); }

	default void move(double xa, double ya, double za, double wa) { throw Err4.unimplemented(); }
}
