package com.iluha168.mc4d.api.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Implemented by {@link net.minecraft.world.level.chunk.ChunkAccess} and its subclasses.
 */
// TODO: actually implement by subclasses
public interface ChunkAccess4 extends BiomeResolver4 {
	int getHeight(Heightmap.Types type, int x, int z, int w);
}
