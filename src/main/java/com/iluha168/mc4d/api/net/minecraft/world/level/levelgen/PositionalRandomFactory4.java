package com.iluha168.mc4d.api.net.minecraft.world.level.levelgen;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;

/**
 * Implemented by {@link PositionalRandomFactory} and its implementations.
 */
public interface PositionalRandomFactory4 {
	default RandomSource at(int x, int y, int z, int w) { throw Err4.unimplemented(); }
}
