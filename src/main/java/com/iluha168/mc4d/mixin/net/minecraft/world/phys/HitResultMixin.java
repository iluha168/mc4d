package com.iluha168.mc4d.mixin.net.minecraft.world.phys;

import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HitResult.class)
abstract class HitResultMixin {
	@Shadow
	@Final
	protected Vec3 location;

	@ModifyReturnValue(method = "distanceTo", at = @At("RETURN"))
	double distanceTo(double dist3D, Entity entity) {
		final double wd = ((Vec4) this.location).w - ((Entity4) entity).getW();
		return dist3D + wd * wd;
	}
}
