package com.iluha168.mc4d.api.net.minecraft.world.level.biome;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.level.biome.Biome;

/**
 * Implemented by {@link Biome}.
 */
public interface Biome4 {
	default int getGrassColor(double x, double z, double w) { throw Err4.unimplemented(); }
}
