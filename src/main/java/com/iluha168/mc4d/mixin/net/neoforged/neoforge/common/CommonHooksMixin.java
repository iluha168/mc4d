package com.iluha168.mc4d.mixin.net.neoforged.neoforge.common;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.sugar.Local;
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
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	private static void onLivingBreathe_particles(
		Level level, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "entity") LivingEntity entity,
		@Local(name = "vec3") Vec3 movement
	) {
		final double w = entity.getW() + entity.getRandom().nextDouble() - entity.getRandom().nextDouble();
		level.addParticle(particle, x, y, z, w, xd, yd, zd, ((Vec4) movement).w);
	}
}
