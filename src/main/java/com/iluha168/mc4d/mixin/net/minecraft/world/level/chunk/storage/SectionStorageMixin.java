package com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk.storage;

import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.storage.SectionStorage4;
import com.iluha168.mc4d.util.Err4;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.concurrent.CompletableFuture;

@Mixin(SectionStorage.class)
class SectionStorageMixin implements SectionStorage4 {
	@Shadow
	@Final
	private LongSet loadedChunks;

	@Shadow
	@Final
	private Long2ObjectMap<CompletableFuture<?>> pendingLoads;

	@Shadow
	@Final
	private Object loadLock;

	@Shadow
	private CompletableFuture<?> tryRead(ChunkPos chunkPos) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Overwrite
	@Deprecated
	public @Nullable CompletableFuture<?> prefetch(int x, int z) {
		throw Err4.arguments2("SectionStorage4#prefetch");
	}
	@Override
	public @Nullable CompletableFuture<?> prefetch(int x, int z, int w) {
		//noinspection SynchronizeOnNonFinalField
		synchronized (this.loadLock) {
			final long chunkKey = ChunkPos4.pack(x, z, w);
			return this.loadedChunks.contains(chunkKey)
				? null
				: this.pendingLoads.computeIfAbsent(chunkKey, _ -> this.tryRead(ChunkPos4.from(x, z, w)));
		}
	}
}
