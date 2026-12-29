package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;

/**
 * Implemented by {@link ClientboundInitializeBorderPacket}.
 */
public interface ClientboundInitializeBorderPacket4 {
	default double getNewCenterW() { throw Err4.unimplemented(); }
}
