package com.iluha168.mc4d.api.net.minecraft.client.particle;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link ParticleEngine}.
 */
public interface ParticleEngine4 {
	@Nullable
	default Particle createParticle(
		ParticleOptions options,
		double x, double y, double z, double w,
		double xa, double ya, double za, double wa
	) { throw Err4.unimplemented(); }
}
