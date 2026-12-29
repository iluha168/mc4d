package com.iluha168.mc4d.mixin.net.minecraft.world.level;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BaseSpawner.class)
class BaseSpawnerMixin {
	@Shadow
	private int spawnRange;

	@Definition(id = "zP", local = @Local(type = double.class, name = "zP"))
	@Expression("zP = @(?)")
	@Inject(method = "clientTick", at = @At("MIXINEXTRAS:EXPRESSION"))
	void clientTick_wP(
		Level level, BlockPos pos, CallbackInfo ci,
		@Share("wP") LocalDoubleRef wP,
		@Local(name = "random") RandomSource random
	) {
		wP.set(pos.getW() + random.nextDouble());
	}
	@Redirect(method = "clientTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	void clientTick_addParticle(Level instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd, @Share("wP") LocalDoubleRef wP) {
		instance.addParticle(particle, x, y, z, wP.get(), xd, yd, zd, zd);
	}

	@Redirect(method = "lambda$serverTick$0", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 serverTick_spawnPos(
		double x, double y, double z,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(argsOnly = true, name = "random") RandomSource random
	) {
		return new Vec4(x, y, z, pos.getW() + (random.nextDouble() - random.nextDouble()) * this.spawnRange + 0.5);
	}
	@Redirect(method = "serverTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;snapTo(DDDFF)V"
	))
	void serverTick(Entity entity, double x, double y, double z, float yRot, float xRot) {
		entity.snapTo(new Vec4(x, y, z, entity.getW()), yRot, xRot);
	}
}
