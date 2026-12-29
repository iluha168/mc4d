package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket}.
 */
public interface ClientboundSetChunkCacheCenterPacket4 {
	default int getW() { throw Err4.unimplemented(); }

	@ApiStatus.Internal
	default void setW(int w) { throw Err4.unimplemented(); }
}
