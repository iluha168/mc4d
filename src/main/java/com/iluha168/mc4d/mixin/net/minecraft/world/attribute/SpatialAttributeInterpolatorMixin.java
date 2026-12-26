package com.iluha168.mc4d.mixin.net.minecraft.world.attribute;

import com.iluha168.mc4d.api.net.minecraft.world.attribute.GaussianSampler4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.GaussianSampler;
import net.minecraft.world.attribute.SpatialAttributeInterpolator;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SpatialAttributeInterpolator.class)
abstract class SpatialAttributeInterpolatorMixin {
	@Redirect(method = "sampleBiomes", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/attribute/GaussianSampler;sample(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/attribute/GaussianSampler$Accumulator;)V"
	))
	private void sampleBiomes(
		Vec3 position, GaussianSampler.Accumulator accumulator,
		@Local(argsOnly = true, name = "biomeResolver") BiomeResolver biomeResolver
	) {
		if (!(biomeResolver instanceof BiomeResolver4 biomeResolver4)) throw Err4.container3();
		GaussianSampler4.sample((Vec4) position, (quartX, quartY, quartZ, quartW, weight) -> {
			final Holder<Biome> biome = biomeResolver4.getBiome(
				QuartPos.toBlock(quartX) + 2,
				QuartPos.toBlock(quartY) + 2,
				QuartPos.toBlock(quartZ) + 2,
				QuartPos.toBlock(quartW) + 2
			);
			this.accumulate(weight, biome.value().getAttributes());
		});
	}

	@Shadow
	public abstract SpatialAttributeInterpolator accumulate(double weight, EnvironmentAttributeMap attributes);
}
