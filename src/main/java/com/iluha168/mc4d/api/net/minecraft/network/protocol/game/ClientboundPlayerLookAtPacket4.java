package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundPlayerLookAtPacket}.
 */
public interface ClientboundPlayerLookAtPacket4 {
	@ApiStatus.Internal
	default void setW(double w) { throw Err4.unimplemented(); }
	default double getW() { throw Err4.unimplemented(); }
}
