package com.iluha168.mc4d.api.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by {@link net.minecraft.world.level.chunk.Strategy}.
 */
public interface Strategy4<T> {
	default int getIndex(int x, int y, int z, int w) { throw Err4.unimplemented(); }
}
