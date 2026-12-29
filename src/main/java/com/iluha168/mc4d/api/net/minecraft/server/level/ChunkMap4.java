package com.iluha168.mc4d.api.net.minecraft.server.level;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.server.level.ServerPlayer;

/**
 * Implemented by {@link net.minecraft.server.level.ChunkMap}.
 */
public interface ChunkMap4 {
	/**
	 * See {@link net.minecraft.server.level.ChunkMap#MAX_VIEW_DISTANCE}.
	 * Even with this lower cap, in 4D the max amount of chunks around a player is still bigger than in 3D.
	 * Moreover, chunks themselves are x{@value net.minecraft.core.SectionPos#SECTION_SIZE} bigger, but that is a different story.
	 */
	int MAX_VIEW_DISTANCE = 8;

	default boolean isChunkTracked(ServerPlayer player, int chunkX, int chunkZ, int chunkW) { throw Err4.unimplemented(); }
}
