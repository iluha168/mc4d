package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BiomeResolver.class)
interface BiomeResolverMixin {
	@Redirect(method = "getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/biome/BiomeResolver;getBiome(III)Lnet/minecraft/core/Holder;"
	))
	private static Holder<Biome> getBiome(BiomeResolver This, int x, int y, int z, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		if (!(This instanceof BiomeResolver4 this4)) throw Err4.container3();
		return this4.getBiome(x, y, z, Vec4i.getW(pos));
	}

	@Overwrite
	@Deprecated
	default PalettedContainer<Holder<Biome>> fillSection(PalettedContainerRO<Holder<Biome>> biomes, int minX, int minY, int minZ) {
		throw Err4.arguments3("BiomeResolver4#fillSection");
	}
}
