package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ServerboundAcceptTeleportationPacket}.
 */
public interface ServerboundAcceptTeleportationPacket4 {
	static ServerboundAcceptTeleportationPacket4 as(ServerboundAcceptTeleportationPacket packet) {
		return (ServerboundAcceptTeleportationPacket4) (Object) packet;
	}

	double w();
	@ApiStatus.Internal
	void setW(double w);

	float wRot();
	@ApiStatus.Internal
	void setWRot(float wRot);

	float vRot();
	@ApiStatus.Internal
	void setVRot(float vRot);
}
