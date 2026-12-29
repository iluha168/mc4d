package com.iluha168.mc4d.api.net.minecraft.commands.arguments.coordinates;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.commands.arguments.coordinates.LocalCoordinates;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link LocalCoordinates}.
 */
public interface LocalCoordinates4 extends Coordinates4 {
	@Override
	default boolean isWRelative() {
		return true;
	}

	/**
	 * Implemented by {@link LocalCoordinates.XYZ}.
	 */
	interface XYZ extends LocalCoordinates4 {
		default double anth() { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default void setAnth(double anth) { throw Err4.unimplemented(); }
	}

	/**
	 * Implemented by {@link net.minecraft.commands.arguments.coordinates.LocalCoordinates.XZ}.
	 */
	interface XZ extends LocalCoordinates4 {
		default double anth() { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default void setAnth(double anth) { throw Err4.unimplemented(); }
	}
}
