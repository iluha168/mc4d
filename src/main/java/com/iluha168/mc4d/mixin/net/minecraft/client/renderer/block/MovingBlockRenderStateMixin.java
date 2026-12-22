package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.block;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.MovingBlockRenderState4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.ColorResolver4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MovingBlockRenderState.class)
class MovingBlockRenderStateMixin implements MovingBlockRenderState4 {
	@Unique private double cameraW;
	@Unique private boolean cameraWNotSet = true;

	@Redirect(method = "getBlockTint", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/ColorResolver;getColor(Lnet/minecraft/world/level/biome/Biome;DD)I"
	))
	int getBlockTint(ColorResolver instance, Biome biome, double x, double z, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		return ((ColorResolver4) instance).getColor(biome, x, z, Vec4i.getW(pos));
	}

	@Override
	public double cameraW() {
		if (this.cameraWNotSet)
			throw Err4.field4missing("cameraW");
		return this.cameraW;
	}
	@Override
	public void setCameraW(double cameraW) {
		this.cameraW = cameraW;
		this.cameraWNotSet = false;
	}
}
