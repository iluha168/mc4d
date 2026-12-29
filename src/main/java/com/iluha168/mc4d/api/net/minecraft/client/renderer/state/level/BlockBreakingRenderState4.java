package com.iluha168.mc4d.api.net.minecraft.client.renderer.state.level;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.BlockAndTintGetter4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;

/**
 * Implemented by {@link BlockBreakingRenderState}.
 */
public interface BlockBreakingRenderState4 extends BlockAndTintGetter4 {
	default void setCameraW(double cameraW) { throw Err4.unimplemented(); }
}
