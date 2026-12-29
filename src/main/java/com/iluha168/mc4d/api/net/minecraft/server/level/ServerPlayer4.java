package com.iluha168.mc4d.api.net.minecraft.server.level;

import com.iluha168.mc4d.api.net.minecraft.world.entity.LivingEntity4;
import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by {@link net.minecraft.server.level.ServerPlayer}.
 */
public interface ServerPlayer4 extends LivingEntity4 {
	default void checkMovementStatistics(double dx, double dy, double dz, double dw) { throw Err4.unimplemented(); }
}
