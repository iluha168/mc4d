package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.state.level;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.state.level.BlockBreakingRenderState4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockBreakingRenderState.class)
class BlockBreakingRenderStateMixin implements BlockBreakingRenderState4 {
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
