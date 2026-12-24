package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.VecDelta;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundMoveEntityPacket}.
 */
public interface ClientboundMoveEntityPacket4 {
	@ApiStatus.Internal	void setWRotPacked(byte wRot);
	@ApiStatus.Internal	byte getWRotPacked();
	float getWRot();

	@ApiStatus.Internal	void setVRotPacked(byte vRot);
	@ApiStatus.Internal	byte getVRotPacked();
	float getVRot();

	/**
	 * Implemented by {@link ClientboundMoveEntityPacket.PosRot}.
	 */
	interface PosRot extends ClientboundMoveEntityPacket4 {
		static ClientboundMoveEntityPacket.PosRot of(int id, VecDelta delta, byte yRot, byte xRot, byte wRot, byte vRot, boolean onGround) {
			final ClientboundMoveEntityPacket.PosRot packet = new ClientboundMoveEntityPacket.PosRot(id, delta, yRot, xRot, onGround);
			final ClientboundMoveEntityPacket4 packet4 = (ClientboundMoveEntityPacket4) packet;
			packet4.setWRotPacked(wRot);
			packet4.setVRotPacked(vRot);
			return packet;
		}
	}

	/**
	 * Implemented by {@link ClientboundMoveEntityPacket.Rot}.
	 */
	interface Rot extends ClientboundMoveEntityPacket4 {
		static ClientboundMoveEntityPacket.Rot of(int id, byte yRot, byte xRot, byte wRot, byte vRot, boolean onGround) {
			final ClientboundMoveEntityPacket.Rot packet = new ClientboundMoveEntityPacket.Rot(id, yRot, xRot, onGround);
			final ClientboundMoveEntityPacket4 packet4 = (ClientboundMoveEntityPacket4) packet;
			packet4.setWRotPacked(wRot);
			packet4.setVRotPacked(vRot);
			return packet;
		}
	}
}
