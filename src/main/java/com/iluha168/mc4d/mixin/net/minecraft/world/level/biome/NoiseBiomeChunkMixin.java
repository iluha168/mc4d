package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.NoiseBiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.PalettedContainer4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeChunk;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoiseBiomeChunk.class)
abstract class NoiseBiomeChunkMixin implements NoiseBiomeResolver4 {
	@Shadow
	@Final
	private static int QUART_PER_SECTION_MASK;

	@Shadow
	@Final
	private PalettedContainerRO<Holder<Biome>>[] noiseBiomeSections;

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

	@Inject(method = "<init>(Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/LevelHeightAccessor;[Lnet/minecraft/world/level/chunk/PalettedContainerRO;)V", at = @At("TAIL"))
	void init(ChunkPos pos, LevelHeightAccessor levelHeightAccessor, PalettedContainerRO<Holder<Biome>>[] noiseBiomeSections, CallbackInfo ci) {
		this.minQuartW = QuartPos.fromSection(ChunkPos4.as(pos).w());
	}

	@Redirect(method = "fillSections", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/PalettedContainerFactory;createForNoiseBiomes(Lnet/minecraft/world/level/chunk/PalettedContainer$Initializer;)Lnet/minecraft/world/level/chunk/PalettedContainer;"
	))
	PalettedContainer<Holder<Biome>> fillSections(
		PalettedContainerFactory containerFactory, PalettedContainer.Initializer<Holder<Biome>> initializer,
		@Local(argsOnly = true, name = "noiseBiomeResolver") NoiseBiomeResolver noiseBiomeResolver,
		@Local(name = "minQuartYInSection") int minQuartYInSection
	) {
		if (!(noiseBiomeResolver instanceof NoiseBiomeResolver4 noiseBiomeResolver4)) throw Err4.container3();
		return containerFactory.createForNoiseBiomes(
			(PalettedContainer4.Initializer<Holder<Biome>>) (quartX, quartY, quartZ, quartW) -> noiseBiomeResolver4.getNoiseBiome(
				this.minQuartX + quartX, minQuartYInSection + quartY, this.minQuartZ + quartZ, this.minQuartW + quartW
			)
		);
	}

	@SuppressWarnings("deprecation")
	@Overwrite
	@Deprecated
	public @NonNull Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3("NoiseBiomeResolver4#getNoiseBiome");
	}
	@SuppressWarnings("unchecked")
	@Override
	public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, int quartW) {
		final int clampedQuartY = Math.clamp(quartY - this.minQuartY, 0, this.ySize - 1);
		final int sectionIndex = QuartPos.toSection(clampedQuartY);
		return ((PalettedContainer4<Holder<Biome>>) this.noiseBiomeSections[sectionIndex]).get(
			quartX & QUART_PER_SECTION_MASK,
			clampedQuartY & QUART_PER_SECTION_MASK,
			quartZ & QUART_PER_SECTION_MASK,
			quartW & QUART_PER_SECTION_MASK
		);
	}
}
