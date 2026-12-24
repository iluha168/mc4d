package com.iluha168.mc4d.api.net.minecraft.world.level.biome;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

/**
 * Implemented by the same classes that implement {@link net.minecraft.world.level.biome.BiomeResolver}.
 */
// TODO implement really by everything
public interface BiomeResolver4 {
	Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ, final int quartW);
}
