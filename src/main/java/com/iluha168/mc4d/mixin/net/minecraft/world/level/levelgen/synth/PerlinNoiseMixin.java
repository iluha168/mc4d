package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.synth;

import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.synth.GradientNoise4;
import com.iluha168.mc4d.math.MathHelpers;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PerlinNoise.class)
abstract class PerlinNoiseMixin extends GradientNoiseMixin {
	@Overwrite
	@Deprecated
	public float get(double x, double z) {
		throw Err4.arguments2("Noise4#get4");
	}
	@Override
	public float get4(double x, double z, double w) {
		return this.get(x, 0.0, z, w);
	}

	@Overwrite
	@Deprecated
	public float get(double x, double y, double z) {
		throw Err4.arguments3("Noise4#get");
	}
	@Override
	public float get(double _x, double _y, double _z, double _w) {
		double x = wrap(_x) + this.offsetX;
		@SuppressWarnings("SuspiciousNameCombination")
		double y = wrap(_y) + this.offsetY;
		double z = wrap(_z) + this.offsetZ;
		double w = wrap(_w) + this.offsetW;
		int floorX = Mth.floor(x);
		int floorY = Mth.floor(y);
		int floorZ = Mth.floor(z);
		int floorW = Mth.floor(w);
		double relativeX = x - floorX;
		double relativeY = y - floorY;
		double relativeZ = z - floorZ;
		double relativeW = w - floorW;
		return (float) this.sampleAndLerp(floorX, floorY, floorZ, floorW, relativeX, relativeY, relativeZ, relativeW, relativeY);
	}

	// TODO noiseWithDerivative

	@Overwrite
	@Deprecated
	protected float sampleAndLerp(int x, int y, int z, float relativeX, float relativeY, float relativeZ, float originalRelativeY) {
		throw Err4.arguments3(null);
	}
	@Unique
	private double sampleAndLerp(int x, int y, int z, int w, double xr, double yr, double zr, double wr, double yrOriginal) {
		int x0 = this.permute(x);
		int x1 = this.permute(x + 1);
		int xy00 = this.permute(x0 + y);
		int xy01 = this.permute(x0 + y + 1);
		int xy10 = this.permute(x1 + y);
		int xy11 = this.permute(x1 + y + 1);
		int xyz000 = this.permute(xy00 + z);
		int xyz001 = this.permute(xy00 + z + 1);
		int xyz010 = this.permute(xy01 + z);
		int xyz011 = this.permute(xy01 + z + 1);
		int xyz100 = this.permute(xy10 + z);
		int xyz101 = this.permute(xy10 + z + 1);
		int xyz110 = this.permute(xy11 + z);
		int xyz111 = this.permute(xy11 + z + 1);
		double d0000 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz000 + w    )).dot(xr      , yr      , zr      , wr      );
		double d1000 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz100 + w    )).dot(xr - 1.0, yr      , zr      , wr      );
		double d0100 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz010 + w    )).dot(xr      , yr - 1.0, zr      , wr      );
		double d1100 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz110 + w    )).dot(xr - 1.0, yr - 1.0, zr      , wr      );
		double d0010 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz001 + w    )).dot(xr      , yr      , zr - 1.0, wr      );
		double d1010 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz101 + w    )).dot(xr - 1.0, yr      , zr - 1.0, wr      );
		double d0110 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz011 + w    )).dot(xr      , yr - 1.0, zr - 1.0, wr      );
		double d1110 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz111 + w    )).dot(xr - 1.0, yr - 1.0, zr - 1.0, wr      );
		double d0001 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz000 + w + 1)).dot(xr      , yr      , zr      , wr - 1.0);
		double d1001 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz100 + w + 1)).dot(xr - 1.0, yr      , zr      , wr - 1.0);
		double d0101 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz010 + w + 1)).dot(xr      , yr - 1.0, zr      , wr - 1.0);
		double d1101 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz110 + w + 1)).dot(xr - 1.0, yr - 1.0, zr      , wr - 1.0);
		double d0011 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz001 + w + 1)).dot(xr      , yr      , zr - 1.0, wr - 1.0);
		double d1011 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz101 + w + 1)).dot(xr - 1.0, yr      , zr - 1.0, wr - 1.0);
		double d0111 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz011 + w + 1)).dot(xr      , yr - 1.0, zr - 1.0, wr - 1.0);
		double d1111 = GradientNoise4.Gradient.as(this.permuteToGrad(xyz111 + w + 1)).dot(xr - 1.0, yr - 1.0, zr - 1.0, wr - 1.0);
		double xAlpha = Mth.smoothstep((float) xr);
		double yAlpha = Mth.smoothstep((float) yrOriginal);
		double zAlpha = Mth.smoothstep((float) zr);
		double wAlpha = Mth.smoothstep((float) wr);
		return MathHelpers.lerp4(
			xAlpha, yAlpha, zAlpha, wAlpha,
			d0000, d1000, d0100, d1100, d0010, d1010, d0110, d1110,
			d0001, d1001, d0101, d1101, d0011, d1011, d0111, d1111
		);
	}

	// TODO addToVolume
	// TODO sampleWithDerivative
	// TODO parityConfigString
}
