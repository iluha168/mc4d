package com.iluha168.mc4d.api.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * Implemented by {@link net.minecraft.world.level.chunk.ChunkGenerator}.
 */
public interface ChunkGenerator4 {
	default NoiseColumn getBaseColumn(final int x, final int z, final int w, final LevelHeightAccessor heightAccessor, final RandomState randomState) { throw Err4.unimplemented(); }
	default int getFirstFreeHeight(int x, int z, int w, Heightmap.Types type, LevelHeightAccessor heightAccessor, RandomState randomState) { throw Err4.unimplemented(); }
	default int getFirstOccupiedHeight(int x, int z, int w, Heightmap.Types type, LevelHeightAccessor heightAccessor, RandomState randomState) { throw Err4.unimplemented(); }
}
