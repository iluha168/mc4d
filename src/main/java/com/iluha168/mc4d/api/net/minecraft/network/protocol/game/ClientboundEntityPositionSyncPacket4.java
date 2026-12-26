package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;

/**
 * Implemented by {@link ClientboundEntityPositionSyncPacket}.
 */
public interface ClientboundEntityPositionSyncPacket4 {
	static ClientboundEntityPositionSyncPacket4 as(ClientboundEntityPositionSyncPacket packet) {
		return (ClientboundEntityPositionSyncPacket4) (Object) packet;
	}

	float wRot();

	float vRot();

	float wHeadRot();
}
