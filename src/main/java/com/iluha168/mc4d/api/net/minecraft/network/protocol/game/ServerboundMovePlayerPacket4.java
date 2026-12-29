package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ServerboundMovePlayerPacket}.
 */
public interface ServerboundMovePlayerPacket4 {
	default double getW(double fallback) { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setW(double w) { throw Err4.unimplemented(); }

	default float getWRot(float fallback) { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setWRot(float wRot) { throw Err4.unimplemented(); }

	default float getVRot(float fallback) { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setVRot(float vRot) { throw Err4.unimplemented(); }
}
