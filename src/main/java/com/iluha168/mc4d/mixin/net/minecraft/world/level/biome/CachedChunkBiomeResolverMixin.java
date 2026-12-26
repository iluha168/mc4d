package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeManager4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.NoiseBiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.PalettedContainer4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.CachedChunkBiomeResolver;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CachedChunkBiomeResolver.class)
abstract class CachedChunkBiomeResolverMixin implements BiomeResolver4 {
	@Shadow
	@Final
	private static int SIZE;

	@Shadow
	@Final
	private Holder<Biome>[] noiseBiomes;

	@Shadow
	@Final
	private double[] fiddle;

	@Shadow
	@Final
	private int ySize;

	@Shadow
	@Final
	private int minQuartX;

	@Shadow
	@Final
	private int minQuartY;

	@Shadow
	@Final
	private int minQuartZ;

	@Unique
	private int minQuartW;

	@Shadow
	private static int getFiddleIndex(int index) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	protected abstract int countPossibleBiomesInSection(int minQuartYInSection);

	@Shadow
	private static int getInterpolationCellEnd(int quart) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private static int getInterpolationCellStart(int quart) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Expression("new ?[@(?)]")
	@ModifyExpressionValue(method = "<init>", at = @At("MIXINEXTRAS:EXPRESSION"))
	int init_size(int original) {
		return original * SIZE; // Another dimension!
	}
	@ModifyConstant(method = "<init>", constant = @Constant(intValue = 3))
	int init_axisCount(int axisCount) {
		return axisCount + 1;
	}
	@Inject(method = "<init>", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/level/biome/CachedChunkBiomeResolver;minQuartZ:I",
		opcode = Opcodes.PUTFIELD
	))
	void init_minQuartW(ChunkAccess chunk, NoiseBiomeResolver noiseBiomeResolver, long biomeZoomSeed, CallbackInfo ci) {
		this.minQuartW = QuartPos.fromSection(ChunkPos4.as(chunk.getPos()).w()) - 1;
	}

	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = @(0)")
	@Inject(method = "fill", at = @At("MIXINEXTRAS:EXPRESSION"))
	void fill_w(NoiseBiomeResolver noiseBiomeResolver, long seed, CallbackInfo ci, @Share("w") LocalIntRef w) {
		w.set(0);
	}
	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = z + @(1)")
	@ModifyExpressionValue(method = "fill", at = @At("MIXINEXTRAS:EXPRESSION")) // IDE is lying
	int fill_incrementW(int one, @Share("w") LocalIntRef w) {
		w.set(w.get() + 1);
		if (w.get() < SIZE) return 0;
		w.set(0);
		return 1;
	}
	@Definition(id = "getIndex", method = "Lnet/minecraft/world/level/biome/CachedChunkBiomeResolver;getIndex(III)I")
	@Expression("this.getIndex(?, ?, ?)")
	@Redirect(method = "fill", at = @At("MIXINEXTRAS:EXPRESSION"))
	int fill_getIndex(CachedChunkBiomeResolver This, int quartX, int quartY, int quartZ, @Share("w") LocalIntRef w) {
		return this.getIndex(quartX, quartY, quartZ, w.get());
	}
	@Redirect(method = "fill", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/biome/NoiseBiomeResolver;getNoiseBiome(III)Lnet/minecraft/core/Holder;"
	))
	Holder<Biome> fill_getNoiseBiome(
		NoiseBiomeResolver noiseBiomeResolver, int quartX, int quartY, int quartZ,
		@Share("w") LocalIntRef w,
		@Share("quartW") LocalIntRef quartW
	) {
		if (!(noiseBiomeResolver instanceof NoiseBiomeResolver4 noiseBiomeResolver4)) throw Err4.container3();
		quartW.set(this.minQuartW + w.get());
		return noiseBiomeResolver4.getNoiseBiome(quartX, quartY, quartZ, quartW.get());
	}
	@Redirect(method = "fill", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/biome/BiomeManager;prepareFiddleSeed(JIII)J"
	))
	long fill_prepareFiddleSeed(long seed, int xRandom, int yRandom, int zRandom, @Share("quartW") LocalIntRef quartW) {
		return BiomeManager4.prepareFiddleSeed(seed, xRandom, yRandom, zRandom, quartW.get());
	}
	@Definition(id = "fiddle", field = "Lnet/minecraft/world/level/biome/CachedChunkBiomeResolver;fiddle:[D")
	@Expression("this.fiddle[? + 2] = ?")
	@Inject(method = "fill", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
	void fill_fiddleW(
		NoiseBiomeResolver noiseBiomeResolver, long seed, CallbackInfo ci,
		@Local(name = "fiddleIndex") int fiddleIndex, @Local(name = "fiddleSeed") long fiddleSeed
	) {
		fiddleSeed = BiomeManager.nextFiddleSeed(seed, fiddleSeed);
		this.fiddle[fiddleIndex + 3] = BiomeManager.getFiddle(fiddleSeed);
	}

	@ModifyConstant(method = "getFiddleIndex", constant = @Constant(intValue = 3))
	private static int getFiddleIndex_axisCount(int axisCount) {
		return axisCount + 1;
	}

	@Overwrite
	@Deprecated
	private int getIndex(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private int getIndex(int quartX, int quartY, int quartZ, int quartW) {
		return ((quartX * SIZE + quartZ) * SIZE + quartW) * this.ySize + quartY;
	}

	@Overwrite
	@Deprecated
	private Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, int quartW) {
		return this.noiseBiomes[this.getIndex(quartX, quartY, quartZ, quartW)];
	}

	@Overwrite
	@Deprecated
	public PalettedContainer<Holder<Biome>> fillSection(PalettedContainerRO<Holder<Biome>> biomes, int minX, int minY, int minZ) {
		throw Err4.arguments3("BiomeResolver4#fillSection");
	}
	@Override
	public PalettedContainer<Holder<Biome>> fillSection(PalettedContainerRO<Holder<Biome>> biomes, int minX, int minY, int minZ, int minW) {
		final int minQuartYInSection = QuartPos.fromBlock(minY) - this.minQuartY;
		final int biomeCount = this.countPossibleBiomesInSection(minQuartYInSection);
		final Holder<Biome> noiseBiome = this.getNoiseBiome(1, minQuartYInSection, 1, 1);
		final PalettedContainer<Holder<Biome>> newBiomes = biomes.recreate(noiseBiome, Mth.ceillog2(biomeCount));
		if (biomeCount > 1) {
			this.fillUpscaledBiomes(newBiomes, minX, minY, minZ, minW);
		}

		return newBiomes;
	}

	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = @(0)")
	@Inject(method = "countPossibleBiomesInSection", at = @At("MIXINEXTRAS:EXPRESSION"))
	void countPossibleBiomesInSection_w(int minQuartYInSection, CallbackInfoReturnable<Integer> cir, @Share("w") LocalIntRef w) {
		w.set(0);
	}
	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = z + @(1)")
	@ModifyExpressionValue(method = "countPossibleBiomesInSection", at = @At("MIXINEXTRAS:EXPRESSION")) // IDE is lying
	int countPossibleBiomesInSection_incrementW(int one, @Share("w") LocalIntRef w) {
		w.set(w.get() + 1);
		if (w.get() < SIZE) return 0;
		w.set(0);
		return 1;
	}
	@Definition(id = "getNoiseBiome", method = "Lnet/minecraft/world/level/biome/CachedChunkBiomeResolver;getNoiseBiome(III)Lnet/minecraft/core/Holder;")
	@Expression("this.getNoiseBiome(?, ?, ?)")
	@Redirect(method = "countPossibleBiomesInSection", at = @At("MIXINEXTRAS:EXPRESSION"))
	Holder<Biome> countPossibleBiomesInSection_getNoiseBiome(CachedChunkBiomeResolver This, int x, int y, int z, @Share("w") LocalIntRef w) {
		return this.getNoiseBiome(x, y, z, w.get());
	}

	@Overwrite
	@Deprecated
	private void fillUpscaledBiomes(PalettedContainer<Holder<Biome>> newBiomes, int minX, int minY, int minZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private void fillUpscaledBiomes(PalettedContainer<Holder<Biome>> newBiomes, int minX, int minY, int minZ, int minW) {
		@SuppressWarnings("unchecked")
		final PalettedContainer4<Holder<Biome>> newBiomes4 = (PalettedContainer4<Holder<Biome>>) newBiomes;
		final int minQuartYBelowSection = QuartPos.fromBlock(minY) - this.minQuartY - 1;

		for (int quartX = 0; quartX < SIZE - 1; quartX++) {
			final int fromX = getInterpolationCellStart(quartX);
			final int toX = getInterpolationCellEnd(quartX);

			for (int quartZ = 0; quartZ < SIZE - 1; quartZ++) {
				final int fromZ = getInterpolationCellStart(quartZ);
				final int toZ = getInterpolationCellEnd(quartZ);

				for (int quartW = 0; quartW < SIZE - 1; quartW++) {
					final int fromW = getInterpolationCellStart(quartW);
					final int toW = getInterpolationCellEnd(quartW);

					for (int quartY = 0; quartY < SIZE - 1; quartY++) {
						final int fromY = getInterpolationCellStart(quartY);
						final int toY = getInterpolationCellEnd(quartY);
						if (this.isUniformCell(quartX, minQuartYBelowSection + quartY, quartZ, quartW)) {
							newBiomes4.fillUnchecked(
								fromX, fromY, fromZ, fromW,
								toX, toY, toZ, toW,
								this.getNoiseBiome(quartX, minQuartYBelowSection + quartY, quartZ, quartW)
							);
						} else {
							this.fillWithQuery(newBiomes4, minX, minY, minZ, minW, fromX, fromY, fromZ, fromW, toX, toZ, toY, toW);
						}
					}
				}
			}
		}
	}

	@Overwrite
	@Deprecated
	private boolean isUniformCell(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private boolean isUniformCell(int quartX, int quartY, int quartZ, int quartW) {
		final Holder<Biome> firstBiome = this.getNoiseBiome(quartX, quartY, quartZ, quartW);
		for (int i = 1; i < 16; i++) {
			final Holder<Biome> cornerBiome = this.getNoiseBiome(
				quartX + (i >> 2 & 1),
				quartY + (i >> 1 & 1),
				quartZ + (i & 1),
				quartW + (i >> 3 & 1)
			);
			if (!firstBiome.equals(cornerBiome)) return false;
		}
		return true;
	}

	@Overwrite
	@Deprecated
	private void fillWithQuery(
		PalettedContainer<Holder<Biome>> newBiomes, int offsetX, int offsetY, int offsetZ, int fromX, int fromY, int fromZ, int toX, int toZ, int toY
	) {
		throw Err4.arguments3(null);
	}
	@Unique
	private void fillWithQuery(
		PalettedContainer4<Holder<Biome>> newBiomes,
		int offsetX, int offsetY, int offsetZ, int offsetW,
		int fromX, int fromY, int fromZ, int fromW,
		int toX, int toY, int toZ, int toW
	) {
		for (int w = fromW; w <= toW; w++)
			for (int y = fromY; y <= toY; y++)
				for (int z = fromZ; z <= toZ; z++)
					for (int x = fromX; x <= toX; x++)
						newBiomes.setUnchecked(x, y, z, w, this.getBiome(offsetX + x, offsetY + y, offsetZ + z, offsetW + w));
	}

	@Overwrite
	@Deprecated
	public Holder<Biome> getBiome(int x, int y, int z) {
		throw Err4.arguments3("BiomeResolver4#getBiome");
	}
	@Override
	public Holder<Biome> getBiome(int x, int y, int z, int w) {
		final int absX = x - 2;
		final int absY = y - 2;
		final int absZ = z - 2;
		final int absW = w - 2;
		final int parentX = (absX >> 2) - this.minQuartX;
		final int parentY = (absY >> 2) - this.minQuartY;
		final int parentZ = (absZ >> 2) - this.minQuartZ;
		final int parentW = (absW >> 2) - this.minQuartW;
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
			final double next = this.getFiddledDistance(this.getIndex(cornerX, cornerY, cornerZ, cornerW), distanceX, distanceY, distanceZ, distanceW);
			if (minFiddledDistance > next) {
				minI = i;
				minFiddledDistance = next;
			}
		}

		final int biomeX = (minI & 4) == 0 ? parentX : parentX + 1;
		final int biomeY = (minI & 2) == 0 ? parentY : parentY + 1;
		final int biomeZ = (minI & 1) == 0 ? parentZ : parentZ + 1;
		final int biomeW = (minI & 8) == 0 ? parentW : parentW + 1;
		return this.getNoiseBiome(biomeX, biomeY, biomeZ, biomeW);
	}

	@Overwrite
	@Deprecated
	private double getFiddledDistance(int index, double distanceX, double distanceY, double distanceZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private double getFiddledDistance(int index, double distanceX, double distanceY, double distanceZ, double distanceW) {
		final int fiddleIndex = getFiddleIndex(index);
		return Mth.square(distanceW + this.fiddle[fiddleIndex + 3])
			 + Mth.square(distanceZ + this.fiddle[fiddleIndex + 2])
			 + Mth.square(distanceY + this.fiddle[fiddleIndex + 1])
			 + Mth.square(distanceX + this.fiddle[fiddleIndex]);
	}
}
