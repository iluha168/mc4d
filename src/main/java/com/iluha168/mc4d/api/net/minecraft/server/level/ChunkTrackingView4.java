package com.iluha168.mc4d.api.net.minecraft.server.level;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.server.level.ChunkTrackingView;
import org.jetbrains.annotations.ApiStatus;

/**
 * Extended by {@link ChunkTrackingView}.
 */
public interface ChunkTrackingView4 {

	default boolean contains(int x, int z, int w) {
		return this.contains(x, z, w, true);
	}

	default boolean containsChunkAround(int chunkX, int chunkZ, int chunkW, int radius) {
		return this.containsChunkAround(chunkX, chunkZ, chunkW, radius, radius, radius, radius, radius, radius);
	}
	default boolean containsChunkAround(
		int chunkX, int chunkZ, int chunkW,
		int negativeXOffset, int xOffset,
		int negativeZOffset, int zOffset,
		int negativeWOffset, int wOffset
	) {
		for (int dx = -negativeXOffset; dx <= xOffset; dx++)
			for (int dz = -negativeZOffset; dz <= zOffset; dz++)
				for (int dw = -negativeWOffset; dw <= wOffset; dw++)
					if (this.contains(chunkX + dx, chunkZ + dz, chunkW + dw))
						return true;
		return false;
	}

	boolean contains(int chunkX, int chunkZ, int chunkW, boolean includeNeighbors);

	default boolean isInViewDistance(int chunkX, int chunkZ, int chunkW) {
		return this.contains(chunkX, chunkZ, chunkW, false);
	}

	static boolean isInViewDistance(int centerX, int centerZ, int centerW, int viewDistance, int chunkX, int chunkZ, int chunkW) {
		return isWithinDistance(centerX, centerZ, centerW, viewDistance, chunkX, chunkZ, chunkW, false);
	}

	static boolean isWithinDistance(int centerX, int centerZ, int centerW, int viewDistance, int chunkX, int chunkZ, int chunkW, boolean includeNeighbors) {
		int bufferRange = includeNeighbors ? 2 : 1;
		long deltaX = Math.max(0, Math.abs(chunkX - centerX) - bufferRange);
		long deltaZ = Math.max(0, Math.abs(chunkZ - centerZ) - bufferRange);
		long deltaW = Math.max(0, Math.abs(chunkW - centerW) - bufferRange);
		long distanceSquared = deltaX * deltaX + deltaZ * deltaZ + deltaW * deltaW;
		int radiusSquared = viewDistance * viewDistance;
		return distanceSquared < radiusSquared;
	}

	/**
	 * Implemented by {@link ChunkTrackingView.Positioned}.
	 */
	interface Positioned extends ChunkTrackingView4 {
		@ApiStatus.Internal
		default int minW() { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default int maxW() { throw Err4.unimplemented(); }
	}
}
