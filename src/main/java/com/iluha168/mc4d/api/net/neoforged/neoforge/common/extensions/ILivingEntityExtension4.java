package com.iluha168.mc4d.api.net.neoforged.neoforge.common.extensions;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import net.minecraft.core.Holder;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.List;

/**
 * Implemented by {@link net.neoforged.neoforge.common.extensions.ILivingEntityExtension}.
 */
public interface ILivingEntityExtension4 {
	default void jumpInLiquid(List<Holder<Fluid>> fluidTypes, double xd, double yd, double zd, double wd) {
		final LivingEntity This = (LivingEntity) this;
		double multiplier = 1;
		for (final Holder<Fluid> fluid : fluidTypes) {
			if (fluid.is(FluidTags.SWIMMABLE)) {
				multiplier = This.getAttributeValue(NeoForgeMod.SWIM_SPEED);
				break;
			}
		}
		This.addDeltaMovement(new Vec4(xd * multiplier, yd * multiplier, zd * multiplier, wd * multiplier));
	}
}
