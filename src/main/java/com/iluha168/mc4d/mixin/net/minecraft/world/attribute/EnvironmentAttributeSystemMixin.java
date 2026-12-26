package com.iluha168.mc4d.mixin.net.minecraft.world.attribute;

import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnvironmentAttributeSystem.class)
class EnvironmentAttributeSystemMixin {
	@Mixin(targets = "net.minecraft.world.attribute.EnvironmentAttributeSystem$BiomeLayer")
	static class BiomeLayerMixin {
		@Redirect(method = "biomeAt", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/biome/BiomeResolver;getBiome(III)Lnet/minecraft/core/Holder;"
		))
		private Holder<Biome> biomeAt(
			BiomeResolver instance, int x, int y, int z,
			@Local(argsOnly = true, name = "pos") Vec3 pos
		) {
			if (!(instance instanceof BiomeResolver4 instance4)) throw Err4.container3();
			return instance4.getBiome(x, y, z, Mth.floor(((Vec4) pos).w));
		}
	}
}
