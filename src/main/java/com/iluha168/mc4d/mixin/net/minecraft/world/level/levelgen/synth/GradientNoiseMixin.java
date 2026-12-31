package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.synth;

import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.synth.GradientNoise4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.GradientNoise;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@Mixin(GradientNoise.class)
abstract class GradientNoiseMixin implements GradientNoise4 {
	@Shadow
	@Final
	protected static GradientNoise.Gradient[] GRADIENT;

	@Shadow
	@Final
	protected double offsetX;

	@Shadow
	@Final
	protected double offsetY;

	@Shadow
	@Final
	protected double offsetZ;
	@Unique
	protected double offsetW;

	@Shadow
	protected abstract int permute(int x);

	@Shadow
	protected abstract GradientNoise.Gradient permuteToGrad(int x);

	@Shadow
	protected static double wrap(double x) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Definition(id = "GRADIENT", field = "Lnet/minecraft/world/level/levelgen/synth/GradientNoise;GRADIENT:[Lnet/minecraft/world/level/levelgen/synth/GradientNoise$Gradient;")
	@Expression("GRADIENT = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static GradientNoise.Gradient[] GRADIENT(GradientNoise.Gradient[] original) {
		// Vanilla has all permutations of (0, +-1, +-1), some repeated to pad the length to a power of 2???
		// In 4D there are 32 permutations of (0, +-1, +-1, +-1).
		final List<GradientNoise.Gradient> unique = Arrays.stream(original).distinct().toList();
		return Stream.concat(
			// Add W = +-1
			unique.stream().flatMap(g -> Stream.of(-1, 1).map(w -> GradientNoise4.Gradient.of(g.x(), g.y(), g.z(), w))),
			// Add W = 0
			unique.stream().flatMap(g -> Stream.of(-1, 1).map(n -> GradientNoise4.Gradient.of(
				g.x() == 0 ? n : g.x(),
				g.y() == 0 ? n : g.y(),
				g.z() == 0 ? n : g.z(),
				0
			))).distinct()
		).toArray(GradientNoise.Gradient[]::new);
	}

	@Inject(method = "<init>(Lnet/minecraft/util/RandomSource;D)V", at = @At("TAIL"))
	void init(RandomSource random, double noiseOffsetScale, CallbackInfo ci) {
		this.offsetW = random.nextDouble() * noiseOffsetScale;
	}

	@ModifyConstant(method = "permuteToGrad", constant = @Constant(intValue = 15))
	int permuteToGrad_mask(int mask) {
		return GRADIENT.length - 1;
	}

	@Overwrite
	@Deprecated
	protected static float gradDot(int hash, float x, float y, float z) {
		throw Err4.arguments3("GradientNoise4.Gradient#dot");
	}

	@Mixin(GradientNoise.Gradient.class)
	static class GradientMixin implements GradientNoise4.Gradient {
		@Shadow
		@Final
		private int x;

		@Shadow
		@Final
		private int y;

		@Shadow
		@Final
		private int z;
		@Unique
		private int w;
		@Unique
		private boolean wNotSet;

		@Override
		public int w() {
			if (this.wNotSet) throw Err4.field4missing("w");
			return this.w;
		}
		@Override
		public void setW(int w) {
			this.w = w;
			this.wNotSet = false;
		}

		@Inject(method = "<init>", at = @At("TAIL"))
		void init(int x, int y, int z, CallbackInfo ci) {
			this.wNotSet = true;
		}

		@Overwrite
		@Deprecated
		public double dot(double x, double y, double z) {
			throw Err4.arguments3("GradientNoise4.Gradient#dot");
		}
		@Override
		public double dot(double x, double y, double z, double w) {
			return this.x * x + this.y * y + this.z * z + this.w() * w;
		}

		@Overwrite
		@Deprecated
		public float dot(float x, float y, float z) {
			throw Err4.arguments3("GradientNoise4.Gradient#dot");
		}
		@Override
		public float dot(float x, float y, float z, float w) {
			return this.x * x + this.y * y + this.z * z + this.w() * w;
		}

		@Overwrite
		@Deprecated
		public float dotXz(float x, float z) {
			throw Err4.arguments2("GradientNoise4.Gradient#dotXzw");
		}
		@Override
		public float dotXzw(float x, float z, float w) {
			return this.x * x + this.z * z + this.w() * w;
		}

		// TODO equals, hashCode, toString
	}
}
