package com.iluha168.mc4d.mixin.net.neoforged.neoforge.common.extensions;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.api.net.neoforged.neoforge.common.extensions.ILivingEntityExtension4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Holder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.ILivingEntityExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(ILivingEntityExtension.class)
interface ILivingEntityExtensionMixin extends ILivingEntityExtension4 {
	@Redirect(method = "goDownInLiquid", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	default Vec3 goDownInLiquid(Vec3 instance, double x, double y, double z) {
		return ((Vec4) instance).add(x, y, z, z);
	}

	@Overwrite
	@Deprecated
	default void jumpInLiquid(List<Holder<Fluid>> fluidTypes, double xd, double yd, double zd) {
		throw Err4.arguments3("ILivingEntityExtension4#jumpInLiquid");
	}
}
