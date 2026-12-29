package com.iluha168.mc4d.api.net.minecraft.client.player;

import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.LivingEntity4;
import com.iluha168.mc4d.util.Err4;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link net.minecraft.client.player.LocalPlayer}.
 */
public interface LocalPlayer4 extends LivingEntity4 {
	/**
	 * A version of {@link Entity4#turn} for the client.
	 * Modifies rot values straight up, with simple addition, instead of calculating Entity's reference frame first.
	 */
	@ApiStatus.Internal
	default void turn_absolute(double xo, double yo, double wo, double vo) { throw Err4.unimplemented(); }
}
