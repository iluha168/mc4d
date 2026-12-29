package com.iluha168.mc4d.api.net.minecraft.world.level.lighting;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.level.BlockGetter;

/**
 * Implemented by {@link net.minecraft.world.level.lighting.ChunkSkyLightSources}.
 */
public interface ChunkSkyLightSources4 {
	default boolean update(BlockGetter level, int x, int y, int z, int w) { throw Err4.unimplemented(); }
	default int getLowestSourceY(int x, int z, int w) { throw Err4.unimplemented(); }
}
