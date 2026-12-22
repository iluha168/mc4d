package com.iluha168.mc4d.mixin.net.minecraft.client.particle;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ParticleGroup.class)
class ParticleGroupMixin {
	@ModifyExpressionValue(method = "add", at = @At(
		value = "INVOKE",
		target = "Ljava/util/Queue;size()I"
	))
	int add(int currentSize) {
		// Increase the cap, because we usually create more particles than vanilla and only a fraction of them is actually rendered.
		return currentSize / SectionPos.SECTION_SIZE;
	}
}
