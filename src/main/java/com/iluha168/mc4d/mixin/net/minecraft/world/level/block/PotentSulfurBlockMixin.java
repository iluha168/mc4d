package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PotentSulfurBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PotentSulfurBlock.class)
class PotentSulfurBlockMixin {
	@Redirect(method = "animateTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/PotentSulfurBlock;spawnBubbleParticlesAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/util/RandomSource;DDD)V"
	))
	void animateTick_spawnBubbleParticlesAt(
		Level level, RandomSource random, double x, double y, double z,
		@Local(argsOnly = true, name = "pos") BlockPos pos
	) {
		spawnBubbleParticlesAt(level, random, x, y, z, Vec4i.getW(pos));
	}
	@Redirect(method = "animateTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"
	))
	void animateTick_playLocalSound(
		Level instance, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean distanceDelay,
		@Local(argsOnly = true, name = "pos") BlockPos pos
	) {
		((Level4) instance).playLocalSound(x, y, z, Vec4i.getW(pos), sound, source, volume, pitch, distanceDelay);
	}

	@Overwrite
	@Deprecated
	private static void spawnBubbleParticlesAt(Level level, RandomSource random, double x, double y, double z) {
		throw Err4.arguments3(null);
	}
	@Unique
	private static void spawnBubbleParticlesAt(Level level, RandomSource random, double x, double y, double z, double w) {
		((Level4) level).addAlwaysVisibleParticle(
			ParticleTypes.SULFUR_BUBBLES,
			x + random.nextFloat(), y + random.nextFloat(), z + random.nextFloat(), w + random.nextFloat(),
			0.0, 0.0, 0.0, 0.0
		);
	}
}
