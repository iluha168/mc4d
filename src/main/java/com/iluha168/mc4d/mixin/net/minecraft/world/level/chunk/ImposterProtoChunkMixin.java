package com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkAccess4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ImposterProtoChunk.class)
abstract class ImposterProtoChunkMixin extends ProtoChunkMixin {
	@Shadow
	@Final
	private LevelChunk wrapped;

	@SuppressWarnings({"deprecation", "RedundantMethodOverride"})
	@Overwrite
	@Deprecated
	public Holder<Biome> getBiome(int x, int y, int z) {
		throw Err4.arguments3("BiomeResolver4#getBiome");
	}
	@Override
	public Holder<Biome> getBiome(int x, int y, int z, int w) {
		return ((ChunkAccess4) this.wrapped).getBiome(x, y, z, w);
	}
}
