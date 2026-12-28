package com.iluha168.mc4d.mixin.net.neoforged.neoforge.common.extensions;

import com.iluha168.mc4d.api.net.neoforged.neoforge.common.extensions.ILivingEntityExtension4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Holder;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.extensions.ILivingEntityExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.List;

@Mixin(ILivingEntityExtension.class)
interface ILivingEntityExtensionMixin extends ILivingEntityExtension4 {
	@Overwrite
	@Deprecated
	default void jumpInLiquid(List<Holder<Fluid>> fluidTypes, double xd, double yd, double zd) {
		throw Err4.arguments3("ILivingEntityExtension4#jumpInLiquid");
	}
}
