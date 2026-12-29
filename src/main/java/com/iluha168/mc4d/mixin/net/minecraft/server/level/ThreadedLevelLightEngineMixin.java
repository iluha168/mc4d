package com.iluha168.mc4d.mixin.net.minecraft.server.level;

import com.iluha168.mc4d.api.net.minecraft.server.level.ThreadedLevelLightEngine4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.util.Err4;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTaskDispatcher;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import org.spongepowered.asm.mixin.*;

import java.util.concurrent.CompletableFuture;
import java.util.function.IntSupplier;

@Mixin(ThreadedLevelLightEngine.class)
abstract
class ThreadedLevelLightEngineMixin implements ThreadedLevelLightEngine4 {
	@Shadow
	@Final
	private ChunkTaskDispatcher taskDispatcher;

	@Shadow
	@Final
	private ObjectList<Pair<ThreadedLevelLightEngine.TaskType, Runnable>> lightTasks;

	@Shadow
	protected abstract void runUpdate();

	@Shadow
	@Final
	private ChunkMap chunkMap;

	@Overwrite
	@Deprecated
	private void addTask(int chunkX, int chunkZ, ThreadedLevelLightEngine.TaskType type, Runnable runnable) {
		throw Err4.arguments2(null);
	}
	@Unique
	private void addTask(int chunkX, int chunkZ, int chunkW, ThreadedLevelLightEngine.TaskType type, Runnable runnable) {
		this.addTask(chunkX, chunkZ, chunkW, this.chunkMap.getChunkQueueLevel(ChunkPos4.pack(chunkX, chunkZ, chunkW)), type, runnable);
	}

	@Overwrite
	@Deprecated
	private void addTask(int chunkX, int chunkZ, IntSupplier level, ThreadedLevelLightEngine.TaskType type, Runnable runnable) {
		throw Err4.arguments2(null);
	}
	@Unique
	private void addTask(int chunkX, int chunkZ, int chunkW, IntSupplier level, ThreadedLevelLightEngine.TaskType type, Runnable runnable) {
		this.taskDispatcher.submit(() -> {
			this.lightTasks.add(Pair.of(type, runnable));
			if (this.lightTasks.size() >= ThreadedLevelLightEngine.DEFAULT_BATCH_SIZE) {
				this.runUpdate();
			}
		}, ChunkPos4.pack(chunkX, chunkZ, chunkW), level);
	}

	@Overwrite
	@Deprecated
	public CompletableFuture<?> waitForPendingTasks(int chunkX, int chunkZ) {
		throw Err4.arguments2(null);
	}
	@Override
	public CompletableFuture<?> waitForPendingTasks(int chunkX, int chunkZ, int chunkW) {
		return CompletableFuture.runAsync(() -> {}, r -> this.addTask(chunkX, chunkZ, chunkW, ThreadedLevelLightEngine.TaskType.POST_UPDATE, r));
	}
}
