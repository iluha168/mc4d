package com.iluha168.mc4d.mixin.net.minecraft.world.level.biome;

import com.iluha168.mc4d.api.net.minecraft.world.level.biome.Biome4;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.synth.Noise4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.levelgen.synth.Noise;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Biome.class)
class BiomeMixin implements Biome4 {
	@Shadow
	@Final
	private @NonNull BiomeSpecialEffects specialEffects;

	@Shadow
	private int getBaseGrassColor() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Redirect(method = "getHeightAdjustedTemperature", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/synth/Noise;get(DD)F"
	))
	float getHeightAdjustedTemperature(Noise instance, double x, double z, BlockPos pos, int seaLevel) {
		return Noise4.as(instance).get4(x, z, pos.getW() / 8.0F);
	}

	@ModifyExpressionValue(method = "shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Z", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/LevelReader;isWaterAt(Lnet/minecraft/core/BlockPos;)Z",
		ordinal = 0
	))
	boolean shouldFreeze(boolean original, LevelReader level, BlockPos pos, boolean checkNeighbors) {
		return original && level.isWaterAt(pos.kata()) && level.isWaterAt(pos.ana());
	}

	@Overwrite
	@Deprecated
	public int getGrassColor(double x, double z) {
		throw Err4.arguments2("Biome4#getGrassColor");
	}
	@Override
	public int getGrassColor(double x, double z, double w) {
		int baseGrassColor = this.getBaseGrassColor();
		return this.specialEffects.grassColorModifier().modifyColor(x, z, w, baseGrassColor);
	}

	@Mixin(targets = "net/minecraft/world/level/biome/Biome$TemperatureModifier$2")
	static class FrozenTemperatureModifierMixin {
		@Definition(id = "FROZEN_TEMPERATURE_NOISE", field = "Lnet/minecraft/world/level/biome/Biome;FROZEN_TEMPERATURE_NOISE:Lnet/minecraft/world/level/levelgen/synth/Noise;")
		@Definition(id = "get", method = "Lnet/minecraft/world/level/levelgen/synth/Noise;get(DD)F")
		@Expression("FROZEN_TEMPERATURE_NOISE.get(?, ?)")
		@Redirect(method = "modifyTemperature", at = @At("MIXINEXTRAS:EXPRESSION"))
		float modifyTemperature_largeVariation(Noise instance, double x, double z, BlockPos pos, float baseTemperature) {
			return Noise4.as(instance).get4(x, z, pos.getW() * 0.05);
		}
		@Definition(id = "BIOME_INFO_NOISE", field = "Lnet/minecraft/world/level/biome/Biome;BIOME_INFO_NOISE:Lnet/minecraft/world/level/levelgen/synth/Noise;")
		@Definition(id = "get", method = "Lnet/minecraft/world/level/levelgen/synth/Noise;get(DD)F")
		@Expression("BIOME_INFO_NOISE.get(? * 0.2, ?)")
		@Redirect(method = "modifyTemperature", at = @At("MIXINEXTRAS:EXPRESSION"))
		float modifyTemperature_edgeVariation(Noise instance, double x, double z, BlockPos pos, float baseTemperature) {
			return Noise4.as(instance).get4(x, z, pos.getW() * 0.2);
		}
		@Definition(id = "BIOME_INFO_NOISE", field = "Lnet/minecraft/world/level/biome/Biome;BIOME_INFO_NOISE:Lnet/minecraft/world/level/levelgen/synth/Noise;")
		@Definition(id = "get", method = "Lnet/minecraft/world/level/levelgen/synth/Noise;get(DD)F")
		@Expression("BIOME_INFO_NOISE.get(? * 0.09, ?)")
		@Redirect(method = "modifyTemperature", at = @At("MIXINEXTRAS:EXPRESSION"))
		float modifyTemperature_smallVariation(Noise instance, double x, double z, BlockPos pos, float baseTemperature) {
			return Noise4.as(instance).get4(x, z, pos.getW() * 0.09);
		}
	}
}
