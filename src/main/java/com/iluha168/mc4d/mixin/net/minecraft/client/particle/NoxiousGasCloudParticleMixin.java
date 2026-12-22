package com.iluha168.mc4d.mixin.net.minecraft.client.particle;

import com.iluha168.mc4d.api.net.minecraft.client.particle.Particle4;
import com.iluha168.mc4d.api.net.minecraft.client.particle.ParticleProvider4;
import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoxiousGasCloudParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NoxiousGasCloudParticle.class)
abstract class NoxiousGasCloudParticleMixin extends ParticleMixin {
	@Redirect(method = "tick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;containing(DDD)Lnet/minecraft/core/BlockPos;"
	))
	BlockPos tick(double x, double y, double z) {
		return BlockPos4.containing(x, y, z, this.w());
	}

	@Redirect(method = "pickRandomParticleSpawnPoint", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	private static Vec3 pickRandomParticleSpawnPoint_horizontalDirection(double x, double y, double z, @Local(name = "random") RandomSource random) {
		return new Vec4(x, y, z, random.nextFloat() - 0.5F);
	}
	@Redirect(method = "pickRandomParticleSpawnPoint", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/Vec3;subtract(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	private static Vec3 pickRandomParticleSpawnPoint_subtract(Vec3 instance, double x, double y, double z) {
		return ((Vec4) instance).subtract(x, y, z, z);
	}

	@Redirect(method = "spawnNoxiousGasParticle", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addAlwaysVisibleParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	private static void spawnNoxiousGasParticle(Level instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd, @Local(argsOnly = true, name = "pos") Vec3 pos) {
		((Level4) instance).addAlwaysVisibleParticle(particle, x, y, z, ((Vec4) pos).w, xd, yd, zd, zd);
	}

	@Mixin(NoxiousGasCloudParticle.Provider.class)
	abstract static class ProviderMixin implements ParticleProvider<SimpleParticleType>, ParticleProvider4<SimpleParticleType> {
		@Override
		public @Nullable Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double w, double xAux, double yAux, double zAux, double wAux, RandomSource random) {
			final Particle particle = this.createParticle(options, level, x, y, z, xAux, yAux, zAux, random);
			//noinspection DataFlowIssue
			((Particle4) particle).init_finish(w);
			return particle;
		}
	}
}
