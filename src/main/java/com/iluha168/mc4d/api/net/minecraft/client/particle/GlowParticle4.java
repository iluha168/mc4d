package com.iluha168.mc4d.api.net.minecraft.client.particle;

import com.iluha168.mc4d.util.Err4;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link net.minecraft.client.particle.GlowParticle}.
 */
public interface GlowParticle4 extends Particle4 {
	@ApiStatus.Internal
	default void GlowSquidProvider_helper(boolean horizontalAux0) { throw Err4.unimplemented(); }
}
