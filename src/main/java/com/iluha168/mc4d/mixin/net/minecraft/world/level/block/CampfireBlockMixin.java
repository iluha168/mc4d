package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CampfireBlock.class)
class CampfireBlockMixin {
	@Redirect(method = "animateTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	void animateTick_addParticle(
		Level level, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(argsOnly = true, name = "random") RandomSource random
	) {
		level.addParticle(particle, x, y, z, pos.getW() + 0.5, xd, yd, zd, random.nextFloat() / 2.0F);
	}

	@Redirect(method = "makeParticles", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addAlwaysVisibleParticle(Lnet/minecraft/core/particles/ParticleOptions;ZDDDDDD)V"
	))
	private static void makeParticles_addAlwaysVisibleParticle(
		Level level, ParticleOptions particle, boolean overrideLimiter, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(name = "random") RandomSource random
	) {
		level.addAlwaysVisibleParticle(particle, x, y, z, pos.getW() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1), xd, yd, zd, zd);
	}
	@Redirect(method = "makeParticles", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	private static void makeParticles_addParticle(
		Level level, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(name = "random") RandomSource random
	) {
		level.addParticle(particle, x, y, z, pos.getW() + 0.5 + random.nextDouble() / 4.0 * (random.nextBoolean() ? 1 : -1), xd, yd, zd, zd);
	}
}
