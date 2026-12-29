package com.iluha168.mc4d.api.net.minecraft.client.particle;

import com.iluha168.mc4d.util.Err4;

/**
 * Implemented by {@link net.minecraft.client.particle.ItemPickupParticle}.
 */
public interface ItemPickupParticle4 extends Particle4 {
	default double targetW() { throw Err4.unimplemented(); }
	default double targetWOld() { throw Err4.unimplemented(); }
}
