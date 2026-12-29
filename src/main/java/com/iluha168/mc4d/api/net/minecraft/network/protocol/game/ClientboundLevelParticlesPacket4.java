package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundLevelParticlesPacket}.
 */
public interface ClientboundLevelParticlesPacket4 {
	static <T extends ParticleOptions> ClientboundLevelParticlesPacket from(
		T particle,
		boolean overrideLimiter,
		boolean alwaysShow,
		double x, double y, double z, double w,
		float xDist, float yDist, float zDist, float wDist,
		float maxSpeed, int count
	) {
		return from(
			particle, overrideLimiter, alwaysShow, x, y, z, w, xDist, yDist, zDist, wDist,
			maxSpeed, maxSpeed, maxSpeed, maxSpeed, count, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT
		);
	}
	static <T extends ParticleOptions> ClientboundLevelParticlesPacket from(
		T particle,
		boolean overrideLimiter,
		boolean alwaysShow,
		double x, double y, double z, double w,
		float xDist, float yDist, float zDist, float wDist,
		float xMaxSpeed, float yMaxSpeed, float zMaxSpeed, float wMaxSpeed,
		int count, ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		final ClientboundLevelParticlesPacket packet = new ClientboundLevelParticlesPacket(
			particle, overrideLimiter, alwaysShow, x, y, z, xDist, yDist, zDist, xMaxSpeed, yMaxSpeed, zMaxSpeed, count, randomizationType
		);
		packet.setW(w);
		packet.setWDist(wDist);
		packet.setWMaxSpeed(wMaxSpeed);
		return packet;
	}

	default double w() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setW(double w) { throw Err4.unimplemented(); }

	default float wDist() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setWDist(float wDist) { throw Err4.unimplemented(); }

	default float wMaxSpeed() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setWMaxSpeed(float wMaxSpeed) { throw Err4.unimplemented(); }
}
