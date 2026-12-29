package com.iluha168.mc4d.api.net.minecraft.client.renderer.block;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.block.BlockAndTintGetter;

/**
 * All implementations of {@link BlockAndTintGetter} also implement {@link BlockAndTintGetter4}.
 */
public interface BlockAndTintGetter4 {
	/** The camera W that block models from this getter are viewed at. */
	default double cameraW() { throw Err4.unimplemented(); }
}
