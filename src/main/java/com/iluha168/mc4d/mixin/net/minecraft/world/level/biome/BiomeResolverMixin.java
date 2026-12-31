package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(BiomeResolver.class)
interface BiomeResolverMixin {
	@Overwrite
	@Deprecated
	default PalettedContainer<Holder<Biome>> fillSection(PalettedContainerRO<Holder<Biome>> biomes, int minX, int minY, int minZ) {
		throw Err4.arguments3("BiomeResolver4#fillSection");
	}
}
