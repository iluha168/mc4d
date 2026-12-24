package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;

/**
 * Implemented by {@link ClientboundLevelChunkPacketData}.
 */
public interface ClientboundLevelChunkPacketData4 {
	void forEachBlockEntityTag(int chunkX, int chunkZ, int chunkW, ClientboundLevelChunkPacketData.BlockEntityTagOutput output);

	/**
	 * Implemented by {@link ClientboundLevelChunkPacketData.BlockEntityInfo}.
	 */
	interface BlockEntityInfo {
		static ClientboundLevelChunkPacketData4.BlockEntityInfo as(ClientboundLevelChunkPacketData.BlockEntityInfo info) {
			return (ClientboundLevelChunkPacketData4.BlockEntityInfo) (Object) info;
		}

		byte packedW();
	}
}
