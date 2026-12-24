package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;

/**
 * Implemented by {@link ClientboundLightUpdatePacket}.
 */
public interface ClientboundLightUpdatePacket4 {
	static ClientboundLightUpdatePacket4 as(ClientboundLightUpdatePacket packet) {
		return (ClientboundLightUpdatePacket4) (Object) packet;
	}

	int w();
}