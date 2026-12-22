package com.iluha168.mc4d.mixin.net.minecraft.world.entity.vehicle.minecart;

import com.iluha168.mc4d.api.net.minecraft.world.level.block.entity.Hopper4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.mixin.net.minecraft.world.entity.EntityMixin;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MinecartHopper.class)
abstract class MinecartHopperMixin extends EntityMixin implements Hopper4 {
	// TODO activateMinecart

	@Override
	public double getLevelW() {
		return this.getW();
	}

	@Redirect(method = "suckInItems", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	AABB suckInItems(AABB instance, double xAdd, double yAdd, double zAdd) {
		return ((AABB4) instance).inflate(xAdd, yAdd, zAdd, zAdd);
	}
}
