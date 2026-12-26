package com.iluha168.mc4d.api.net.minecraft.world.level.biome;

import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.PalettedContainer4;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;

/**
 * Implemented by the same classes that implement {@link net.minecraft.world.level.biome.BiomeResolver}.
 */
// TODO implement really by everything
public interface BiomeResolver4 {
	Holder<Biome> getBiome(int x, int y, int z, int w);

	default PalettedContainer<Holder<Biome>> fillSection(PalettedContainerRO<Holder<Biome>> biomes, int minX, int minY, int minZ, int minW) {
		final PalettedContainer<Holder<Biome>> newBiomes = biomes.recreate();
		@SuppressWarnings("unchecked")
		final PalettedContainer4<Holder<Biome>> newBiomes4 = (PalettedContainer4<Holder<Biome>>) newBiomes;

		for (int w = 0; w < SectionPos.SECTION_SIZE; w++)
			for (int y = 0; y < SectionPos.SECTION_SIZE; y++)
				for (int z = 0; z < SectionPos.SECTION_SIZE; z++)
					for (int x = 0; x < SectionPos.SECTION_SIZE; x++)
						newBiomes4.setUnchecked(x, y, z, w, this.getBiome(minX + x, minY + y, minZ + z, minW + w));
		return newBiomes;
	}
}
