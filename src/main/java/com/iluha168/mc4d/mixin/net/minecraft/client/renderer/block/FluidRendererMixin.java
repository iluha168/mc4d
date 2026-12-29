package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.block;

import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Arrays;
import java.util.Iterator;

@Mixin(FluidRenderer.class)
class FluidRendererMixin {
	@Redirect(method = "tesselate", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/Direction$Plane;iterator()Ljava/util/Iterator;"
	))
	Iterator<Direction> tesselate_HORIZONTAL(Direction.Plane instance) {
		// TODO remove when 4D renderer
		return Arrays.stream(new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}).iterator();
	}
}
