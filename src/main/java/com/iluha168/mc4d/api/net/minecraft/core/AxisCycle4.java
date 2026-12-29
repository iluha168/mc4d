package com.iluha168.mc4d.api.net.minecraft.core;

import net.minecraft.core.AxisCycle;
import net.minecraft.core.Direction;

/**
 * <b>All {@link AxisCycle}</b> instances implement {@link AxisCycle4}.
 */
public interface AxisCycle4 {
	AxisCycle TRANSPOSE = AxisCycle.valueOf("TRANSPOSE");

	int cycle(int x, int y, int z, int w, Direction.Axis axis);
	double cycle(double x, double y, double z, double w, Direction.Axis axis);
}
