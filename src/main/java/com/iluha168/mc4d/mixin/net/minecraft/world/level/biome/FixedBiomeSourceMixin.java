package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import com.iluha168.mc4d.api.net.minecraft.world.level.biome.NoiseBiomeResolver4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FixedBiomeSource;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FixedBiomeSource.class)
abstract class FixedBiomeSourceMixin implements NoiseBiomeResolver4 {
	@Shadow
	@Final
	private Holder<Biome> biome;

	@SuppressWarnings("deprecation")
	@Overwrite
	@Deprecated
	public @NonNull Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3("NoiseBiomeResolver4#getNoiseBiome");
	}
	@Override
	public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, int quartW) {
		return this.biome;
	}

	// TODO findBiomeHorizontal
	// TODO findClosestBiome3d
	// TODO getBiomesWithin
}
