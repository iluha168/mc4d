package com.iluha168.mc4d.api.net.minecraft.world.phys.shapes;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * <b>All {@link net.minecraft.world.phys.shapes.VoxelShape}</b> instances implement {@link VoxelShape4}.
 */
public interface VoxelShape4 {
	default void forAllEdges(Shapes4.DoubleLineConsumer consumer) { throw Err4.unimplemented(); }
	default void forAllBoxes(Shapes4.DoubleLineConsumer consumer) { throw Err4.unimplemented(); }

	default double min(Direction.Axis aAxis, double b, double c, double d) { throw Err4.unimplemented(); }
	default double max(Direction.Axis aAxis, double b, double c, double d) { throw Err4.unimplemented(); }

	default VoxelShape move(double dx, double dy, double dz, double dw) { throw Err4.unimplemented(); }

	/** The 3D slice of this shape at {@code w}. Custom method, not a vanilla fix. */
	default VoxelShape sliceW(double w) { throw Err4.unimplemented(); }
}
