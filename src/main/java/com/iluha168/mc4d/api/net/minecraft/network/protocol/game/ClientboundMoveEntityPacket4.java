package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.VecDelta;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundMoveEntityPacket}.
 */
public interface ClientboundMoveEntityPacket4 {
	@ApiStatus.Internal
	default void setWRotPacked(byte wRot) { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default byte getWRotPacked() { throw Err4.unimplemented(); }
	default float getWRot() { throw Err4.unimplemented(); }

	@ApiStatus.Internal
	default void setVRotPacked(byte vRot) { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default byte getVRotPacked() { throw Err4.unimplemented(); }
	default float getVRot() { throw Err4.unimplemented(); }

	/**
	 * Implemented by {@link ClientboundMoveEntityPacket.PosRot}.
	 */
	interface PosRot extends ClientboundMoveEntityPacket4 {
		static ClientboundMoveEntityPacket.PosRot of(int id, VecDelta delta, byte yRot, byte xRot, byte wRot, byte vRot, boolean onGround) {
			final ClientboundMoveEntityPacket.PosRot packet = new ClientboundMoveEntityPacket.PosRot(id, delta, yRot, xRot, onGround);
			packet.setWRotPacked(wRot);
			packet.setVRotPacked(vRot);
			return packet;
		}
	}

	/**
	 * Implemented by {@link ClientboundMoveEntityPacket.Rot}.
	 */
	interface Rot extends ClientboundMoveEntityPacket4 {
		static ClientboundMoveEntityPacket.Rot of(int id, byte yRot, byte xRot, byte wRot, byte vRot, boolean onGround) {
			final ClientboundMoveEntityPacket.Rot packet = new ClientboundMoveEntityPacket.Rot(id, yRot, xRot, onGround);
			packet.setWRotPacked(wRot);
			packet.setVRotPacked(vRot);
			return packet;
		}
	}
}
