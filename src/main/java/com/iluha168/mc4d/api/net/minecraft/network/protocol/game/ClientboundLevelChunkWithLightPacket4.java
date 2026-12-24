package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;

/**
 * Implemented by {@link ClientboundLevelChunkWithLightPacket}.
 */
public interface ClientboundLevelChunkWithLightPacket4 {
	static ClientboundLevelChunkWithLightPacket4 as(ClientboundLevelChunkWithLightPacket packet) {
		return (ClientboundLevelChunkWithLightPacket4) (Object) packet;
	}

	int w();
}
