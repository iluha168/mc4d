package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelAccessor4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DragonEggBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DragonEggBlock.class)
public class DragonEggBlockMixin {
	@Redirect(method = "teleport", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"
	))
	BlockPos teleport_offset(BlockPos instance, int x, int y, int z, @Local(name = "random") RandomSource random) {
		return ((BlockPos4) instance).offset(x, y, z, random.nextInt(16) - random.nextInt(16));
	}
	@Redirect(method = "teleport", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	void teleport_addParticle(
		Level level, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(name = "random") RandomSource random,
		@Local(name = "testPos") BlockPos testPos,
		@Local(name = "d") double d
	) {
		final float wa = (random.nextFloat() - 0.5F) * 0.2F;
		final double w = Mth.lerp(d, Vec4i.getW(testPos), Vec4i.getW(pos)) + (random.nextDouble() - 0.5) + 0.5;
		((LevelAccessor4) level).addParticle(particle, x, y, z, w, xd, yd, zd, wa);
	}
}
