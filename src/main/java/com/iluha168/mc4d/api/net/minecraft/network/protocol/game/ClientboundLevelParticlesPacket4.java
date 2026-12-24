package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundLevelParticlesPacket}.
 */
public interface ClientboundLevelParticlesPacket4 {
	static ClientboundLevelParticlesPacket4 as(ClientboundLevelParticlesPacket packet) {
		return (ClientboundLevelParticlesPacket4) (Object) packet;
	}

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
		final ClientboundLevelParticlesPacket4 packet4 = ClientboundLevelParticlesPacket4.as(packet);
		packet4.setW(w);
		packet4.setWDist(wDist);
		packet4.setWMaxSpeed(wMaxSpeed);
		return packet;
	}

	double w();
	@ApiStatus.Internal
	void setW(double w);

	float wDist();
	@ApiStatus.Internal
	void setWDist(float wDist);

	float wMaxSpeed();
	@ApiStatus.Internal
	void setWMaxSpeed(float wMaxSpeed);
}
