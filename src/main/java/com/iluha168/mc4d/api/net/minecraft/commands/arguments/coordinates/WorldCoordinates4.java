package com.iluha168.mc4d.api.net.minecraft.commands.arguments.coordinates;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.commands.arguments.coordinates.WorldCoordinate;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NonNull;

/**
 * Implemented by {@link net.minecraft.commands.arguments.coordinates.WorldCoordinates}.
 * <p>
 * For world coordinates, the layout is x:x, y:y, z:z, w:w.
 * For rotation coordinates, the layout is x:xRot, y:yRot, z:wRot, w:vRot.
 */
public interface WorldCoordinates4 extends Coordinates4 {
	@NonNull
	default WorldCoordinate w() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setW(WorldCoordinate w) { throw Err4.unimplemented(); }
}
