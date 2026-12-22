package com.iluha168.mc4d.mixin.net.neoforged.neoforge.common;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelAccessor4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CommonHooks.class)
class CommonHooksMixin {
	// TODO onLivingKnockBack
	// TODO isLivingOnLadder

	@Redirect(method = "onLivingBreathe", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;containing(DDD)Lnet/minecraft/core/BlockPos;"
	))
	private static BlockPos onLivingBreathe_containing(double x, double y, double z, @Local(argsOnly = true, name = "entity") LivingEntity entity) {
		return BlockPos4.containing(x, y, z, ((Entity4) entity).getW());
	}
	@Redirect(method = "onLivingBreathe", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	private static void onLivingBreathe_particles(
		Level level, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "entity") LivingEntity entity,
		@Local(name = "vec3") Vec3 movement
	) {
		final double w = ((Entity4) entity).getW() + entity.getRandom().nextDouble() - entity.getRandom().nextDouble();
		((LevelAccessor4) level).addParticle(particle, x, y, z, w, xd, yd, zd, ((Vec4) movement).w);
	}

	@Redirect(method = "dispenseUseOnContext", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	private static Vec3 dispenseUseOnContext(double x, double y, double z, @Local(name = "pos") BlockPos pos, @Local(name = "blockFace") Direction blockFace) {
		return new Vec4(x, y, z, Vec4i.getW(pos) + 0.5 + Direction4.as(blockFace).getStepW() * 0.5);
	}
}
