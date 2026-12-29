package com.iluha168.mc4d.api.net.minecraft.gametest.framework;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Implemented by {@link GameTestHelper}.
 */
public interface GameTestHelper4 {
	default void pullLever(int x, int y, int z, int w) { throw Err4.unimplemented(); }
}
