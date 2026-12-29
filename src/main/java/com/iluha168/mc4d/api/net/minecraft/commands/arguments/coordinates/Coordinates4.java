package com.iluha168.mc4d.api.net.minecraft.commands.arguments.coordinates;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by implementations of {@link net.minecraft.commands.arguments.coordinates.Coordinates}.
 */
public interface Coordinates4 {
	default boolean isWRelative() { throw Err4.unimplemented(); }
}
