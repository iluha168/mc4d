package com.iluha168.mc4d.mixin.net.minecraft.world.entity.vehicle.minecart;

import com.iluha168.mc4d.api.net.minecraft.world.level.LevelAccessor4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.mixin.net.minecraft.world.entity.EntityMixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecartFurnace.class)
abstract class MinecartFurnaceMixin extends EntityMixin {
	@Shadow
	@Final
	private static Vec3 DEFAULT_PUSH;

	@Shadow
	public Vec3 push;

	@Redirect(method = "tick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	void tick(Level instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd) {
		((LevelAccessor4) instance).addParticle(particle, x, y, z, this.getW(), xd, yd, zd, zd);
	}

	@Redirect(method = "applyNaturalSlowdown", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/Vec3;multiply(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 applyNaturalSlowdown(Vec3 instance, double xScale, double yScale, double zScale) {
		return ((Vec4) instance).multiply(xScale, yScale, zScale, zScale);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	void addAdditionalSaveData(ValueOutput output, CallbackInfo ci) {
		output.putDouble("PushW", ((Vec4) this.push).w);
	}

	@ModifyExpressionValue(method = "readAdditionalSaveData", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 readAdditionalSaveData(Vec3 original, @Local(argsOnly = true, name = "input") ValueInput input) {
		final double wPush = input.getDoubleOr("PushW", ((Vec4) DEFAULT_PUSH).w);
		return new Vec4(original.x, original.y, original.z, wPush);
	}
}
