package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link net.minecraft.network.protocol.game.ServerboundUseItemPacket}.
 */
public interface ServerboundUseItemPacket4 {
	default float wRot() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setWRot(float wRot) { throw Err4.unimplemented(); }

	default float vRot() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setVRot(float vRot) { throw Err4.unimplemented(); }
}
