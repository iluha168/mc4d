package com.iluha168.mc4d.api.net.minecraft.client.renderer.blockentity.state;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.blockentity.state.LecternRenderState;

/**
 * Implemented by {@link LecternRenderState}.
 */
public interface LecternRenderState4 {
	default float wRot() { throw Err4.unimplemented(); }
	default void setWRot(float wRot) { throw Err4.unimplemented(); }
}
