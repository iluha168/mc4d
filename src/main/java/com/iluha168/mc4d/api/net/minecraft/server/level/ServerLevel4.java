package com.iluha168.mc4d.api.net.minecraft.server.level;

import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerPlayer;

/**
 * Implemented by {@link net.minecraft.server.level.ServerLevel}.
 */
public interface ServerLevel4 extends Level4 {
	default <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed
	) { throw Err4.unimplemented(); }

	default <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) { throw Err4.unimplemented(); }

	default <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double xSpeed, double ySpeed, double zSpeed, double wSpeed
	) { throw Err4.unimplemented(); }

	default <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double xSpeed, double ySpeed, double zSpeed, double wSpeed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) { throw Err4.unimplemented(); }

	default <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed
	) { throw Err4.unimplemented(); }

	default <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) { throw Err4.unimplemented(); }

	default <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double xSpeed, double ySpeed, double zSpeed, double wSpeed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) { throw Err4.unimplemented(); }

	default <T extends ParticleOptions> boolean sendParticles(
		ServerPlayer player,
		T particle,
		boolean overrideLimiter,
		boolean alwaysShow,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed
	) { throw Err4.unimplemented(); }

	default boolean setChunkForced(int chunkX, int chunkZ, int chunkW, boolean forced) { throw Err4.unimplemented(); }
}
