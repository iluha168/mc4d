package com.iluha168.mc4d.api.com.mojang.blaze3d.audio;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by {@link com.mojang.blaze3d.audio.Library}
 */
public interface Library4 {
	default boolean supportsStereoAngles() { throw Err4.unimplemented(); }
}
