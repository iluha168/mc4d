package com.iluha168.mc4d.api.net.minecraft.world.level.biome;

import net.minecraft.util.LinearCongruentialGenerator;

/**
 * Implemented by {@link net.minecraft.world.level.biome.BiomeManager}.
 */
public interface BiomeManager4 extends BiomeResolver4, NoiseBiomeResolver4 {
	static long prepareFiddleSeed(long seed, int xRandom, int yRandom, int zRandom, int wRandom) {
		long fiddleSeed = LinearCongruentialGenerator.next(seed, xRandom);
		fiddleSeed = LinearCongruentialGenerator.next(fiddleSeed, yRandom);
		fiddleSeed = LinearCongruentialGenerator.next(fiddleSeed, zRandom);
		fiddleSeed = LinearCongruentialGenerator.next(fiddleSeed, wRandom);
		fiddleSeed = LinearCongruentialGenerator.next(fiddleSeed, xRandom);
		fiddleSeed = LinearCongruentialGenerator.next(fiddleSeed, yRandom);
		fiddleSeed = LinearCongruentialGenerator.next(fiddleSeed, zRandom);
		return LinearCongruentialGenerator.next(fiddleSeed, wRandom);
	}
}
