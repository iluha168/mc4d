package com.iluha168.mc4d.api.net.minecraft.client.multiplayer;

import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkSource4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

public interface ClientChunkCache4 extends ChunkSource4 {
	default void replaceBiomes(int chunkX, int chunkZ, int chunkW, FriendlyByteBuf readBuffer) { throw Err4.unimplemented(); }
	@Nullable
	default LevelChunk replaceWithPacketData(int chunkX, int chunkZ, int chunkW, ClientboundLevelChunkPacketData chunkData) { throw Err4.unimplemented(); }
	default void updateViewCenter(int x, int z, int w) { throw Err4.unimplemented(); }

	interface Storage {
		default int viewCenterW() { throw Err4.unimplemented(); }
		default void setViewCenterW(int viewCenterW) { throw Err4.unimplemented(); }

		default int getIndex(int chunkX, int chunkZ, int chunkW) { throw Err4.unimplemented(); }
		default void onSectionEmptinessChanged(int sectionX, int sectionY, int sectionZ, int sectionW, boolean empty) { throw Err4.unimplemented(); }
		default boolean inRange(int chunkX, int chunkZ, int chunkW) { throw Err4.unimplemented(); }
	}
}
