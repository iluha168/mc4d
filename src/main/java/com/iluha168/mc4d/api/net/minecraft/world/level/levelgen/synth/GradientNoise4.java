package com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.synth;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.level.levelgen.synth.GradientNoise;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link GradientNoise}.
 */
public interface GradientNoise4 extends Noise4 {
	/**
	 * Implemented by {@link GradientNoise.Gradient}.
	 */
	interface Gradient {
		static GradientNoise.Gradient of(int x, int y, int z, int w) {
			final GradientNoise.Gradient gradient = new GradientNoise.Gradient(x, y, z);
			gradient.setW(w);
			return gradient;
		}

		default int w() { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default void setW(int w) { throw Err4.unimplemented(); }

		default double dot(double x, double y, double z, double w) { throw Err4.unimplemented(); }
		default float dot(float x, float y, float z, float w) { throw Err4.unimplemented(); }

		default float dotXzw(float x, float z, float w) { throw Err4.unimplemented(); }
	}
}
