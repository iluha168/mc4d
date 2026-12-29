package com.iluha168.mc4d.api.net.minecraft.client.resources.sounds;

import com.iluha168.mc4d.util.Err4;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by implementations of {@link net.minecraft.client.resources.sounds.SoundInstance}.
 */
public interface SoundInstance4 {
	default double getW() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setW(double w) { throw Err4.unimplemented(); }
}
