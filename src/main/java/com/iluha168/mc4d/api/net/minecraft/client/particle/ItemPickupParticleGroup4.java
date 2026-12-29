package com.iluha168.mc4d.api.net.minecraft.client.particle;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.particle.ItemPickupParticleGroup;

/**
 * Implemented by {@link ItemPickupParticleGroup}.
 */
public interface ItemPickupParticleGroup4 {
	/**
	 * Implemented by {@link ItemPickupParticleGroup.ParticleInstance}.
	 */
	interface ParticleInstance {
		default double wOffset() { throw Err4.unimplemented(); }
	}
}
