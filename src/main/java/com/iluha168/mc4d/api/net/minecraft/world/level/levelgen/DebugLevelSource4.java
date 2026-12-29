package com.iluha168.mc4d.api.net.minecraft.world.level.levelgen;

import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkGenerator4;
import net.minecraft.world.level.levelgen.DebugLevelSource;

/**
 * Implemented by {@link DebugLevelSource}.
 */
public interface DebugLevelSource4 extends ChunkGenerator4 {
	/**
	 * The debug world consists of a single 3D slice for convenience, this is the block coordinate for which slice.
	 * Not configurable, do not change, I am just avoiding magic values.
	 */
	int SLICE_W = 1;
}
