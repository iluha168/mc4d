package com.iluha168.mc4d.api.net.minecraft.world.level.biome;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import org.jspecify.annotations.NonNull;

/**
 * Implemented by the same classes that implement {@link NoiseBiomeResolver}.
 */
// TODO implement really by everything
@FunctionalInterface
public interface NoiseBiomeResolver4 extends NoiseBiomeResolver {
	@Override
	@Deprecated
	default @NonNull Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ) {
		throw Err4.arguments3("NoiseBiomeResolver4#getNoiseBiome");
	}
	Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ, final int quartW);

	// TODO getBiomesWithin
}
