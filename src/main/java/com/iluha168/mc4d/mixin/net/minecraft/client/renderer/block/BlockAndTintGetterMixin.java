package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.block;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.BlockAndTintGetter4;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockAndTintGetter.class)
interface BlockAndTintGetterMixin extends BlockAndTintGetter4 {
	@Mixin(targets = "net/minecraft/client/renderer/block/BlockAndTintGetter$1")
	class EMPTYMixin implements BlockAndTintGetter4 {
		@Override
		public double cameraW() {
			return Double.NEGATIVE_INFINITY;
		}
	}
}
