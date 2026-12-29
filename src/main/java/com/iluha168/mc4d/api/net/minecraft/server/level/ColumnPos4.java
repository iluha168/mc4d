package com.iluha168.mc4d.api.net.minecraft.server.level;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.server.level.ColumnPos;

/**
 * Implemented by {@link ColumnPos}.
 */
public interface ColumnPos4 {
	int COORD_BITS = Long.SIZE / 3;
	long COORD_MASK = (1L << COORD_BITS) - 1L;

	default int w() { throw Err4.unimplemented(); }
	default void setW(int w) { throw Err4.unimplemented(); }

	static long asLong(int x, int z, int w) {
		return x & COORD_MASK | (z & COORD_MASK) << COORD_BITS | (w & COORD_MASK) << (COORD_BITS*2);
	}

	static int getW(long pos) {
		return (int)(pos >>> (COORD_BITS*2) & COORD_MASK);
	}
	// TODO everything
}
