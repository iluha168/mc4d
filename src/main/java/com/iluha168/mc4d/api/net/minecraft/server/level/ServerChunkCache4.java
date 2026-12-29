package com.iluha168.mc4d.api.net.minecraft.server.level;

import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkSource4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

import java.util.concurrent.CompletableFuture;

/**
 * Implemented by {@link net.minecraft.server.level.ServerChunkCache}.
 */
public interface ServerChunkCache4 extends ChunkSource4 {
	default CompletableFuture<ChunkResult<ChunkAccess>> getChunkFuture(int x, int z, int w, ChunkStatus targetStatus, boolean loadOrGenerate) { throw Err4.unimplemented(); }
}
