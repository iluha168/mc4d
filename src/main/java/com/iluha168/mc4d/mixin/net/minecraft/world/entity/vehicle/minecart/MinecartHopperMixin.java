package com.iluha168.mc4d.mixin.net.minecraft.world.entity.vehicle.minecart;

import com.iluha168.mc4d.mixin.net.minecraft.world.entity.EntityMixin;
import com.iluha168.mc4d.mixin.net.minecraft.world.level.block.entity.HopperMixin;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MinecartHopper.class)
abstract class MinecartHopperMixin extends EntityMixin implements HopperMixin {
	// TODO activateMinecart

	@Override
	public double getLevelW() {
		return this.getW();
	}
}
