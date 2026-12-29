package com.iluha168.mc4d.api.net.minecraft.world.entity.vehicle.minecart;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link NewMinecartBehavior}.
 */
public interface NewMinecartBehavior4 {
	// TODO everything else

	/**
	 * Implemented by {@link NewMinecartBehavior.MinecartStep}.
	 */
	interface MinecartStep {
		static NewMinecartBehavior.MinecartStep from(Vec3 position, Vec3 movement, float yRot, float xRot, float wRot, float vRot, float weight) {
			final NewMinecartBehavior.MinecartStep step = new NewMinecartBehavior.MinecartStep(position, movement, yRot, xRot, weight);
			step.setWRot(wRot);
			step.setVRot(vRot);
			return step;
		}


		default float wRot() { throw Err4.unimplemented(); }
		default float vRot() { throw Err4.unimplemented(); }

		@ApiStatus.Internal
		default void setWRot(float wRot) { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default void setVRot(float vRot) { throw Err4.unimplemented(); }
	}

	// TODO everything else
}
