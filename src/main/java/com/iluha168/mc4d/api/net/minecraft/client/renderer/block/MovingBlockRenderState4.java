package com.iluha168.mc4d.api.net.minecraft.client.renderer.block;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.block.MovingBlockRenderState;

/**
 * Implemented by {@link MovingBlockRenderState}.
 */
public interface MovingBlockRenderState4 extends BlockAndTintGetter4 {
	default void setCameraW(double cameraW) { throw Err4.unimplemented(); }
}
