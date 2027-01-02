package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BaseFireBlock.class)
abstract
class BaseFireBlockMixin extends BlockMixin {
	@Shadow
	protected abstract boolean canBurn(BlockState state);

	@Redirect(method = "animateTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	void animateTick_addParticle_3(
		Level instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(argsOnly = true, name = "random") RandomSource random
	) {
		final double ww = pos.getW() + random.nextDouble();
		instance.addParticle(particle, x, y, z, ww, xd, yd, zd, zd);
	}
	@Inject(method = "animateTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;above()Lnet/minecraft/core/BlockPos;"
	))
	void animateTick_addParticle_4(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		final double posW = pos.getW();

		if (this.canBurn(level.getBlockState(pos.kata()))) {
			for (int i = 0; i < 2; i++) {
				final double xx = pos.getX() + random.nextDouble();
				final double yy = pos.getY() + random.nextDouble();
				final double zz = pos.getZ() + random.nextDouble();
				final double ww = posW       + random.nextDouble() * 0.1F;
				level.addParticle(ParticleTypes.LARGE_SMOKE, xx, yy, zz, ww, 0.0, 0.0, 0.0, 0.0);
			}
		}

		if (this.canBurn(level.getBlockState(pos.ana()))) {
			for (int i = 0; i < 2; i++) {
				final double xx = pos.getX() + random.nextDouble();
				final double yy = pos.getY() + random.nextDouble();
				final double zz = pos.getZ() + random.nextDouble();
				final double ww = posW   + 1 - random.nextDouble() * 0.1F;
				level.addParticle(ParticleTypes.LARGE_SMOKE, xx, yy, zz, ww, 0.0, 0.0, 0.0, 0.0);
			}
		}
	}

	// TODO onPlace
	// TODO isPortal
}
