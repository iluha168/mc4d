package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundPlayerRotationPacket}.
 */
public interface ClientboundPlayerRotationPacket4 {
	default float wRot() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setWRot(float wRot) { throw Err4.unimplemented(); }

	default boolean relativeW() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setRelativeW(boolean relativeW) { throw Err4.unimplemented(); }

	default float vRot() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setVRot(float vRot) { throw Err4.unimplemented(); }

	default boolean relativeV() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setRelativeV(boolean relativeV) { throw Err4.unimplemented(); }


	static ClientboundPlayerRotationPacket from(float yRot, boolean relativeY, float xRot, boolean relativeX, float wRot, boolean relativeW, float vRot, boolean relativeV) {
		final ClientboundPlayerRotationPacket packet = new ClientboundPlayerRotationPacket(yRot, relativeY, xRot, relativeX);
		packet.setWRot(wRot);
		packet.setRelativeW(relativeW);
		packet.setVRot(vRot);
		packet.setRelativeV(relativeV);
		return packet;
	}
}
