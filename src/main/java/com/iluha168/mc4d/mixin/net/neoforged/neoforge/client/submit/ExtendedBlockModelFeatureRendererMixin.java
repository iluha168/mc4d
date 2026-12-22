package com.iluha168.mc4d.mixin.net.neoforged.neoforge.client.submit;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.submit.ExtendedBlockModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings("UnstableApiUsage")
@Mixin(ExtendedBlockModelFeatureRenderer.class)
class ExtendedBlockModelFeatureRendererMixin {
	@Redirect(method = "<clinit>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/Direction;values()[Lnet/minecraft/core/Direction;"
	))
	private static Direction[] DIRECTIONS() {
		// TODO remove when 4D renderer
		return new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
	}
}
