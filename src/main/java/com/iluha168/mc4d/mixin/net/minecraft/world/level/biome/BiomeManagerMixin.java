package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeManager4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.LinearCongruentialGenerator;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BiomeManager.class)
class BiomeManagerMixin implements BiomeManager4 {
	@Shadow
	@Final
	private long biomeZoomSeed;

	@Shadow
	private static double getFiddle(long rval) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	@Final
	private BiomeResolver noiseBiomeSource;

	@Redirect(method = "getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/biome/BiomeManager;getBiome(III)Lnet/minecraft/core/Holder;"
	))
	Holder<Biome> getBiome(BiomeManager instance, int x, int y, int z, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		return ((BiomeManager4) instance).getBiome(x, y, z, Vec4i.getW(pos));
	}

	@Overwrite
	@Deprecated
	public Holder<Biome> getBiome(int x, int y, int z) {
		throw Err4.arguments3("BiomeManager4#getBiome");
	}
	@Override
	public Holder<Biome> getBiome(int x, int y, int z, int w) {
		if (!(this.noiseBiomeSource instanceof BiomeResolver4 noiseBiomeSource4)) {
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

	@Overwrite
	@Deprecated
	public Holder<Biome> getNoiseBiomeAtPosition(double x, double y, double z) {
		throw Err4.arguments3("BiomeManager4#getNoiseBiomeAtPosition");
	}
	public Holder<Biome> getNoiseBiomeAtPosition(double x, double y, double z, double w) {
		int quartX = QuartPos.fromBlock(Mth.floor(x));
		int quartY = QuartPos.fromBlock(Mth.floor(y));
		int quartZ = QuartPos.fromBlock(Mth.floor(z));
		int quartW = QuartPos.fromBlock(Mth.floor(w));
		return this.getNoiseBiomeAtQuart(quartX, quartY, quartZ, quartW);
	}

	@Redirect(method = "getNoiseBiomeAtPosition(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/biome/BiomeManager;getNoiseBiomeAtQuart(III)Lnet/minecraft/core/Holder;"
	))
	Holder<Biome> getNoiseBiomeAtPosition(BiomeManager instance, int quartX, int quartY, int quartZ, @Local(argsOnly = true, name = "blockPos") BlockPos blockPos) {
		final int quartW = QuartPos.fromBlock(Vec4i.getW(blockPos));
		return ((BiomeManager4) instance).getNoiseBiomeAtQuart(quartX, quartY, quartZ, quartW);
	}

	@Overwrite
	@Deprecated
	public Holder<Biome> getNoiseBiomeAtQuart(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3("BiomeManager4#getNoiseBiomeAtQuart");
	}
	@Override
	public Holder<Biome> getNoiseBiomeAtQuart(int quartX, int quartY, int quartZ, int quartW) {
		return ((BiomeResolver4) this.noiseBiomeSource).getNoiseBiome(quartX, quartY, quartZ, quartW);
	}

	@Overwrite
	@Deprecated
	private static double getFiddledDistance(long seed, int xRandom, int yRandom, int zRandom, double distanceX, double distanceY, double distanceZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private static double getFiddledDistance(long seed, int xRandom, int yRandom, int zRandom, int wRandom, double distanceX, double distanceY, double distanceZ, double distanceW) {
		long rval = LinearCongruentialGenerator.next(seed, xRandom);
		rval = LinearCongruentialGenerator.next(rval, yRandom);
		rval = LinearCongruentialGenerator.next(rval, zRandom);
		rval = LinearCongruentialGenerator.next(rval, wRandom);
		rval = LinearCongruentialGenerator.next(rval, xRandom);
		rval = LinearCongruentialGenerator.next(rval, yRandom);
		rval = LinearCongruentialGenerator.next(rval, zRandom);
		rval = LinearCongruentialGenerator.next(rval, wRandom);
		double fiddleX = getFiddle(rval);
		rval = LinearCongruentialGenerator.next(rval, seed);
		double fiddleY = getFiddle(rval);
		rval = LinearCongruentialGenerator.next(rval, seed);
		double fiddleZ = getFiddle(rval);
		rval = LinearCongruentialGenerator.next(rval, seed);
		double fiddleW = getFiddle(rval);
		return Mth.square(distanceW + fiddleW)
			 + Mth.square(distanceZ + fiddleZ)
			 + Mth.square(distanceY + fiddleY)
			 + Mth.square(distanceX + fiddleX);
	}
}
