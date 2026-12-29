package com.iluha168.mc4d.api.net.minecraft.server.level;

import com.iluha168.mc4d.util.Err4;

import java.util.concurrent.CompletableFuture;

/**
 * Implemented by {@link net.minecraft.server.level.ThreadedLevelLightEngine}.
 */
public interface ThreadedLevelLightEngine4 {
	default CompletableFuture<?> waitForPendingTasks(int chunkX, int chunkZ, int chunkW) { throw Err4.unimplemented(); }
}
