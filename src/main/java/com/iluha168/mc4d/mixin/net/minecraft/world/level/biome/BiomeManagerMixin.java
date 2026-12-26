package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeManager4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.NoiseBiomeResolver4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.*;

@Mixin(BiomeManager.class)
class BiomeManagerMixin implements BiomeManager4 {
	@Shadow
	@Final
	private long biomeZoomSeed;

	@Shadow
	@Final
	private NoiseBiomeResolver noiseBiomeSource;

	@Shadow
	public static long nextFiddleSeed(long seed, long fiddleSeed) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	public static double getFiddle(long rval) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Overwrite
	@Deprecated
	public Holder<Biome> getBiome(int x, int y, int z) {
		throw Err4.arguments3("BiomeManager4#getBiome");
	}
	@Override
	public Holder<Biome> getBiome(int x, int y, int z, int w) {
		if (!(this.noiseBiomeSource instanceof NoiseBiomeResolver4 noiseBiomeSource4)) {
			throw Err4.container3();
		}
		final int absX = x - 2;
		final int absY = y - 2;
		final int absZ = z - 2;
		final int absW = w - 2;
		final int parentX = absX >> 2;
		final int parentY = absY >> 2;
		final int parentZ = absZ >> 2;
		final int parentW = absW >> 2;
		final double fractX = (absX & 3) / 4.0;
		final double fractY = (absY & 3) / 4.0;
		final double fractZ = (absZ & 3) / 4.0;
		final double fractW = (absW & 3) / 4.0;
		int minI = 0;
		double minFiddledDistance = Double.POSITIVE_INFINITY;

		for (int i = 0; i < 16; i++) {
			final boolean xEven = (i & 4) == 0;
			final boolean yEven = (i & 2) == 0;
			final boolean zEven = (i & 1) == 0;
			final boolean wEven = (i & 8) == 0;
			final int cornerX = xEven ? parentX : parentX + 1;
			final int cornerY = yEven ? parentY : parentY + 1;
			final int cornerZ = zEven ? parentZ : parentZ + 1;
			final int cornerW = wEven ? parentW : parentW + 1;
			final double distanceX = xEven ? fractX : fractX - 1.0;
			final double distanceY = yEven ? fractY : fractY - 1.0;
			final double distanceZ = zEven ? fractZ : fractZ - 1.0;
			final double distanceW = wEven ? fractW : fractW - 1.0;
			final double next = getFiddledDistance(this.biomeZoomSeed, cornerX, cornerY, cornerZ, cornerW, distanceX, distanceY, distanceZ, distanceW);
			if (minFiddledDistance > next) {
				minI = i;
				minFiddledDistance = next;
			}
		}

		final int biomeX = (minI & 4) == 0 ? parentX : parentX + 1;
		final int biomeY = (minI & 2) == 0 ? parentY : parentY + 1;
		final int biomeZ = (minI & 1) == 0 ? parentZ : parentZ + 1;
		final int biomeW = (minI & 8) == 0 ? parentW : parentW + 1;
		return noiseBiomeSource4.getNoiseBiome(biomeX, biomeY, biomeZ, biomeW);
	}

	@SuppressWarnings("deprecation")
	@Overwrite
	@Deprecated
	public @NonNull Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3("NoiseBiomeResolver4#getNoiseBiome");
	}
	@Override
	public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, int quartW) {
		if (!(this.noiseBiomeSource instanceof NoiseBiomeResolver4 noiseBiomeSource4)) throw Err4.container3();
		return noiseBiomeSource4.getNoiseBiome(quartX, quartY, quartZ, quartW);
	}

	@Overwrite
	@Deprecated
	private static double getFiddledDistance(long seed, int xRandom, int yRandom, int zRandom, double distanceX, double distanceY, double distanceZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private static double getFiddledDistance(long seed, int xRandom, int yRandom, int zRandom, int wRandom, double distanceX, double distanceY, double distanceZ, double distanceW) {
		long fiddleSeed = BiomeManager4.prepareFiddleSeed(seed, xRandom, yRandom, zRandom, wRandom);
		final double fiddleX = getFiddle(fiddleSeed);
		fiddleSeed = nextFiddleSeed(seed, fiddleSeed);
		final double fiddleY = getFiddle(fiddleSeed);
		fiddleSeed = nextFiddleSeed(seed, fiddleSeed);
		final double fiddleZ = getFiddle(fiddleSeed);
		fiddleSeed = nextFiddleSeed(seed, fiddleSeed);
		final double fiddleW = getFiddle(fiddleSeed);
		return Mth.square(distanceW + fiddleW)
			 + Mth.square(distanceZ + fiddleZ)
			 + Mth.square(distanceY + fiddleY)
			 + Mth.square(distanceX + fiddleX);
	}

	@Overwrite
	@Deprecated
	public static long prepareFiddleSeed(long seed, int xRandom, int yRandom, int zRandom) {
		throw Err4.arguments3("BiomeManager4#prepareFiddleSeed");
	}
}
