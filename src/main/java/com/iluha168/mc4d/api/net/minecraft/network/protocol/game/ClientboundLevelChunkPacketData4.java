package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;

/**
 * Implemented by {@link ClientboundLevelChunkPacketData}.
 */
public interface ClientboundLevelChunkPacketData4 {
	default void forEachBlockEntityTag(int chunkX, int chunkZ, int chunkW, ClientboundLevelChunkPacketData.BlockEntityTagOutput output) { throw Err4.unimplemented(); }

	/**
	 * Implemented by {@link ClientboundLevelChunkPacketData.BlockEntityInfo}.
	 */
	interface BlockEntityInfo {
		default byte packedW() { throw Err4.unimplemented(); }
	}
}
