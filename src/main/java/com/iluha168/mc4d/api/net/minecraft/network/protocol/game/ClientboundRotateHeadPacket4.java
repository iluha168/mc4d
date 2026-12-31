package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundRotateHeadPacket}.
 */
public interface ClientboundRotateHeadPacket4 {
	@ApiStatus.Internal
	default void setWHeadRotPacked(byte wHeadRot) { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default byte getWHeadRotPacked() { throw Err4.unimplemented(); }
	default float getWHeadRot() { throw Err4.unimplemented(); }
}
