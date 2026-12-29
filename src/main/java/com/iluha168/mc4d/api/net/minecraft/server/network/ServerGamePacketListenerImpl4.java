package com.iluha168.mc4d.api.net.minecraft.server.network;

import com.iluha168.mc4d.util.Err4;

/**
 * {@link net.minecraft.server.network.ServerGamePacketListenerImpl} implements this interface.
 */
public interface ServerGamePacketListenerImpl4 {
	default void teleport(double x, double y, double z, double w, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
}
