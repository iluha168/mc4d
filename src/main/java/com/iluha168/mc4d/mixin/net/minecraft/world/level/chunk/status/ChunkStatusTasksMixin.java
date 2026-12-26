package com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk.status;

import com.iluha168.mc4d.api.net.minecraft.util.StaticCache3D;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.NoiseBiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkAccess4;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.NoiseBiomeChunk;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Objects;

@Mixin(ChunkStatusTasks.class)
class ChunkStatusTasksMixin {
	// TODO everything else

	@Redirect(method = "makeNoiseBiomeResolver", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/util/StaticCache2D;create(IIILnet/minecraft/util/StaticCache2D$Initializer;)Lnet/minecraft/util/StaticCache2D;"
	))
	private static StaticCache2D<NoiseBiomeResolver> makeNoiseBiomeResolver_cache(
		int centerX, int centerZ, int range, StaticCache2D.Initializer<NoiseBiomeResolver> initializer,
		@Local(argsOnly = true, name = "pos") ChunkPos pos,
		@Local(argsOnly = true, name = "chunks") StaticCache2D<GenerationChunkHolder> chunks
	) {
		final StaticCache3D<GenerationChunkHolder> chunks3 = (StaticCache3D<GenerationChunkHolder>) chunks;
		return StaticCache3D.create(centerX, centerZ, ChunkPos4.as(pos).w(), range, (x, z, w) -> {
			final ChunkAccess latestChunk = Objects.requireNonNull(chunks3.get(x, z, w).getLatestChunk());
			if (latestChunk instanceof ProtoChunk protoChunk) {
				final NoiseBiomeChunk noiseBiomeChunk = protoChunk.getNoiseBiomeChunk();
				if (noiseBiomeChunk != null) {
					return noiseBiomeChunk;
				}
			}

			final ChunkAccess4 latestChunk4 = (ChunkAccess4) latestChunk;
			return (NoiseBiomeResolver4) (quartX, quartY, quartZ, quartW) -> latestChunk4.getBiome(
				QuartPos.toBlock(quartX), QuartPos.toBlock(quartY), QuartPos.toBlock(quartZ), QuartPos.toBlock(quartW)
			);
		});
	}
	@ModifyReturnValue(method = "makeNoiseBiomeResolver", at = @At("RETURN"))
	private static NoiseBiomeResolver makeNoiseBiomeResolver(
		NoiseBiomeResolver original,
		@Local(name = "unpackedChunkNoiseBiomeResolvers") StaticCache2D<NoiseBiomeResolver> resolvers
	) {
		final StaticCache3D<NoiseBiomeResolver> resolvers3 = (StaticCache3D<NoiseBiomeResolver>) resolvers;
		return (NoiseBiomeResolver4) (quartX, quartY, quartZ, quartW) -> {
			final NoiseBiomeResolver chunkNoiseBiomeResolver = resolvers3.get(QuartPos.toSection(quartX), QuartPos.toSection(quartZ), QuartPos.toSection(quartW));
			return ((NoiseBiomeResolver4) chunkNoiseBiomeResolver).getNoiseBiome(quartX, quartY, quartZ, quartW);
		};
	}

	// TODO everything else
}
