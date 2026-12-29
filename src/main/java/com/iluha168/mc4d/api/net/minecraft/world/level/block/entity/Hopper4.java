package com.iluha168.mc4d.api.net.minecraft.world.level.block.entity;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by everything that implements {@link net.minecraft.world.level.block.entity.Hopper}.
 */
public interface Hopper4 {
	default double getLevelW() { throw Err4.unimplemented(); }
}
