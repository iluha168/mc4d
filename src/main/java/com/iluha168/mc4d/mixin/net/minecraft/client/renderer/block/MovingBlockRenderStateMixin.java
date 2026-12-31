package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.block;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.MovingBlockRenderState4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MovingBlockRenderState.class)
class MovingBlockRenderStateMixin implements MovingBlockRenderState4 {
	@Unique
	private double cameraW;
	@Unique
	private boolean cameraWNotSet = true;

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
