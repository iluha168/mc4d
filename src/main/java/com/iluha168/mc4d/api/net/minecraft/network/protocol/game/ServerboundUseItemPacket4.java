package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link net.minecraft.network.protocol.game.ServerboundUseItemPacket}.
 */
public interface ServerboundUseItemPacket4 {
	static ServerboundUseItemPacket4 as(net.minecraft.network.protocol.game.ServerboundUseItemPacket packet) {
		return (ServerboundUseItemPacket4) (Object) packet;
	}

	float wRot();
	@ApiStatus.Internal
	void setWRot(float wRot);

	float vRot();
	@ApiStatus.Internal
	void setVRot(float vRot);
}
