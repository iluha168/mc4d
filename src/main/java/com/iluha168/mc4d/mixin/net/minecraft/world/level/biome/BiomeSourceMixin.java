package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import net.minecraft.world.level.biome.BiomeSource;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BiomeSource.class)
abstract class BiomeSourceMixin {
	// TODO getBiomesWithin
	// TODO findBiomeHorizontal
	// TODO findClosestBiome3d
}
