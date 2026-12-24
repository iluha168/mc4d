package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.synth;

import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.synth.Noise4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.level.levelgen.synth.NoiseStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(NoiseStack.class)
class NoiseStackMixin implements Noise4 {
	@Shadow
	@Final
	protected NoiseStack.Layer[] layers;

	@Overwrite
	@Deprecated
	public float get(double x, double y, double z) {
		throw Err4.arguments3("Noise4#get");
	}
	@Override
	public float get(double x, double y, double z, double w) {
		float value = 0.0F;

		for (final NoiseStack.Layer layer : this.layers) {
			final double frequency = layer.frequency();
			value += layer.amplitude() * Noise4.as(layer.noise()).get(x * frequency, y * frequency, z * frequency, w * frequency);
		}

		return value;
	}

	@Overwrite
	@Deprecated
	public float get(double x, double z) {
		throw Err4.arguments2("Noise4#get4");
	}
	@Override
	public float get4(double x, double z, double w) {
		float value = 0.0F;

		for (final NoiseStack.Layer layer : this.layers) {
			final double frequency = layer.frequency();
			value += layer.amplitude() * Noise4.as(layer.noise()).get4(x * frequency, z * frequency, w * frequency);
		}

		return value;
	}

	// TODO addToVolume
	// TODO Perlin
	// TODO SmearedPerlin
}
