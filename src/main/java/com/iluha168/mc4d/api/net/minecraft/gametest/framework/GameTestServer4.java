package com.iluha168.mc4d.api.net.minecraft.gametest.framework;

import com.iluha168.mc4d.api.net.minecraft.server.MinecraftServer4;
import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;

/**
 * Implemented by {@link net.minecraft.gametest.framework.GameTestServer}.
 */
public interface GameTestServer4 extends MinecraftServer4 {
	int TEST_POSITION_RANGE = (Level4.MAX_LEVEL_SIZE - 16) / 2;
}
