package com.iluha168.mc4d.mixin.net.minecraft.client.resources.sounds;

import net.minecraft.client.resources.sounds.UnderLiquidSubSound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(UnderLiquidSubSound.class)
class UnderLiquidSubSoundMixin extends AbstractSoundInstanceMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	void init(CallbackInfo ci) {
		this.setW(0.0);
	}
}
