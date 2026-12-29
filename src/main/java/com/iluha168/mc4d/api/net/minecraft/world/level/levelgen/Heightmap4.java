package com.iluha168.mc4d.api.net.minecraft.world.level.levelgen;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Implemented by {@link net.minecraft.world.level.levelgen.Heightmap}.
 */
public interface Heightmap4 {
	default boolean update(int localX, int localY, int localZ, int localW, BlockState state) { throw Err4.unimplemented(); }
	default int getFirstAvailable(int x, int z, int w) { throw Err4.unimplemented(); }
	default int getHighestTaken(int x, int z, int w) { throw Err4.unimplemented(); }
	default void setHeight(int x, int z, int w, int height) { throw Err4.unimplemented(); }
}
