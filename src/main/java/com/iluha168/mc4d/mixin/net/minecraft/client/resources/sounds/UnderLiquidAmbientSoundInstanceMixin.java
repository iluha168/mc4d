package com.iluha168.mc4d.mixin.net.minecraft.client.resources.sounds;

import net.minecraft.client.resources.sounds.UnderLiquidAmbientSoundInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(UnderLiquidAmbientSoundInstance.class)
class UnderLiquidAmbientSoundInstanceMixin extends AbstractSoundInstanceMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	void init(CallbackInfo ci) {
		this.setW(0.0);
	}
}
