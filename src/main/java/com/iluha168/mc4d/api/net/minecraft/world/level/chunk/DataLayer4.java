package com.iluha168.mc4d.api.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.SectionPos;

/**
 * Implemented by {@link net.minecraft.world.level.chunk.DataLayer}.
 */
public interface DataLayer4 {
	int NIBBLE_SIZE = SectionPos.SECTION_BITS;
	int NIBBLES_PER_BYTE = (Byte.SIZE / NIBBLE_SIZE);
	int LAYER_SIZE = SectionPos.SECTION_SIZE * SectionPos.SECTION_SIZE * SectionPos.SECTION_SIZE / NIBBLES_PER_BYTE;
	int SIZE = LAYER_SIZE * SectionPos.SECTION_SIZE;

	default int get(int x, int y, int z, int w) { throw Err4.unimplemented(); }
	default void set(int x, int y, int z, int w, int val) { throw Err4.unimplemented(); }
}
