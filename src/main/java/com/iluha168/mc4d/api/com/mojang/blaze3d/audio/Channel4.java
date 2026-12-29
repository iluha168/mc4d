package com.iluha168.mc4d.api.com.mojang.blaze3d.audio;

import com.iluha168.mc4d.util.Err4;
import com.mojang.blaze3d.audio.Channel;

/**
 * Implemented by {@link Channel}.
 */
public interface Channel4 {
	/** How far (at least) in W the sound has to be for decorrelation mode. */
	double W_NEAR = 0.5;

	/** @return has the mode changed */
	default boolean setStereoMode(boolean stereo) { throw Err4.unimplemented(); }

	default void setStereoAngle(float angleRadians) { throw Err4.unimplemented(); }
}
