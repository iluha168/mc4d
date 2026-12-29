package com.iluha168.mc4d.api.net.minecraft.server.level;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by {@link net.minecraft.server.level.ServerEntity}.
 */
public interface ServerEntity4 {
	default float getLastSentWRot() { throw Err4.unimplemented(); }
	default float getLastSentVRot() { throw Err4.unimplemented(); }
	default float getLastSentWHeadRot() { throw Err4.unimplemented(); }
}
