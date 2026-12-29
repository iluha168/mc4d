package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundAddEntityPacket}.
 */
public interface ClientboundAddEntityPacket4 {
	@ApiStatus.Internal
	default void init_finish(double w, float wRot, float vRot, double wHeadRot) { throw Err4.unimplemented(); }

	default double getW() { throw Err4.unimplemented(); }
	default float getWRot() { throw Err4.unimplemented(); }
	default float getVRot() { throw Err4.unimplemented(); }
	default float getWHeadRot() { throw Err4.unimplemented(); }
}
