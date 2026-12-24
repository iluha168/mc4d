package com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.synth;

import net.minecraft.world.level.levelgen.synth.Noise;
import org.jspecify.annotations.NonNull;

/**
 * Implemented by everything that implements {@link Noise}.
 */
// TODO implement actually by everything
public interface Noise4 {
	static @NonNull Noise4 as(@NonNull Noise noise) {
		return (Noise4) noise;
	}

	/** {@link Noise#get(double, double)} */
	float get4(double x, double z, double w);

	float get(double x, double y, double z, double w);

	// TODO addToVolume
}
