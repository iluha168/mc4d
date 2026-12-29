package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SporeBlossomBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SporeBlossomBlock.class)
class SporeBlossomBlockMixin {
	@Redirect(method = "animateTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V",
		ordinal = 0
	))
	void animateTick_addParticleFalling(
		Level instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(argsOnly = true, name = "random") RandomSource random
	) {
		final double wFalling = pos.getW() + random.nextDouble();
		instance.addParticle(particle, x, y, z, wFalling, xd, yd, zd, zd);
	}
	@Redirect(method = "animateTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;set(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	BlockPos.MutableBlockPos animateTick_set(
		BlockPos.MutableBlockPos ambientPos, int x, int y, int z,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(argsOnly = true, name = "random") RandomSource random
	) {
		return ambientPos.set(x, y, z, pos.getW() + Mth.nextInt(random, -10, 10));
	}
	@Redirect(method = "animateTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V",
		ordinal = 1
	))
	void animateTick_addParticleAmbient(
		Level instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(name = "ambientPos") BlockPos.MutableBlockPos ambientPos,
		@Local(argsOnly = true, name = "random") RandomSource random
	) {
		instance.addParticle(particle, x, y, z, ambientPos.getW() + random.nextDouble(), xd, yd, zd, zd);
	}
}
