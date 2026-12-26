package com.iluha168.mc4d.api.net.minecraft.commands.arguments.coordinates;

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
	interface XYZ {
		static XYZ as(LocalCoordinates.XYZ coordinates) {
			return (XYZ) (Object) coordinates;
		}

		double anth();
		@ApiStatus.Internal
		void setAnth(double anth);
	}

	/**
	 * Implemented by {@link net.minecraft.commands.arguments.coordinates.LocalCoordinates.XZ}.
	 */
	interface XZ {
		static XZ as(LocalCoordinates.XZ coordinates) {
			return (XZ) (Object) coordinates;
		}

		double anth();
		@ApiStatus.Internal
		void setAnth(double anth);
	}
}
