package com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.synth;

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
		static GradientNoise4.Gradient as(GradientNoise.Gradient gradient) {
			return (GradientNoise4.Gradient) (Object) gradient;
		}

		static GradientNoise.Gradient of(int x, int y, int z, int w) {
			final GradientNoise.Gradient gradient = new GradientNoise.Gradient(x, y, z);
			GradientNoise4.Gradient.as(gradient).setW(w);
			return gradient;
		}

		int w();
		@ApiStatus.Internal
		void setW(int w);

		double dot(double x, double y, double z, double w);
		float dot(float x, float y, float z, float w);

		float dotXzw(float x, float z, float w);
	}
}
