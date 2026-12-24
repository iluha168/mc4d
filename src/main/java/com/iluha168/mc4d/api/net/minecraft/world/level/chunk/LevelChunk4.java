package com.iluha168.mc4d.api.net.minecraft.world.level.chunk;

import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Implemented by {@link LevelChunk}.
 */
public interface LevelChunk4 {
	void replaceWithPacketData(int chunkX, int chunkZ, int chunkW, ClientboundLevelChunkPacketData chunkData);
}
