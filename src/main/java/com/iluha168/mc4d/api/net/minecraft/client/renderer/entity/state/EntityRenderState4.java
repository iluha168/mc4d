package com.iluha168.mc4d.api.net.minecraft.client.renderer.entity.state;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/**
 * Implemented by {@link EntityRenderState}.
 */
public interface EntityRenderState4 {
	default double w() { throw Err4.unimplemented(); }
	default void setW(double w) { throw Err4.unimplemented(); }

	// TODO ShadowPiece when 4D renderer
}
