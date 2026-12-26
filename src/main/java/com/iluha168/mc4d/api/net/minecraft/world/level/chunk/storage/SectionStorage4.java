package com.iluha168.mc4d.api.net.minecraft.world.level.chunk.storage;

import org.jspecify.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Implemented by {@link net.minecraft.world.level.chunk.storage.SectionStorage}.
 */
public interface SectionStorage4 {
	@Nullable CompletableFuture<?> prefetch(int x, int z, int w);
}
