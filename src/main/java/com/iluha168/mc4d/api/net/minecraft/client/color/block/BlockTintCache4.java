package com.iluha168.mc4d.api.net.minecraft.client.color.block;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by {@link net.minecraft.client.color.block.BlockTintCache}.
 */
public interface BlockTintCache4 {
	default void invalidateForChunk(int chunkX, int chunkZ, int chunkW) { throw Err4.unimplemented(); }

	/**
	 * Implemented by {@link net.minecraft.client.color.block.BlockTintCache.LatestCacheInfo}.
	 */
	interface LatestCacheInfo {
		default int w() { throw Err4.unimplemented(); }
		default void setW(int w) { throw Err4.unimplemented(); }
	}
}
