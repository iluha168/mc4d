package com.iluha168.mc4d.api.net.minecraft.client.particle;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by the same classes that implement {@link ParticleProvider}.
 */
public interface ParticleProvider4<T extends ParticleOptions> {
	@Nullable
	default Particle createParticle(
		T options, ClientLevel level,
		double x, double y, double z, double w,
		double xAux, double yAux, double zAux, double wAux,
		RandomSource random
	) { throw Err4.unimplemented(); }

	// Sprite has no uses?..
}
