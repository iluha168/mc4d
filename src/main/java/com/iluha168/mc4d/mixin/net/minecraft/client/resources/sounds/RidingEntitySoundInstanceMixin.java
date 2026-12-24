package com.iluha168.mc4d.mixin.net.minecraft.client.resources.sounds;

import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import net.minecraft.client.resources.sounds.RidingEntitySoundInstance;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RidingEntitySoundInstance.class)
class RidingEntitySoundInstanceMixin extends AbstractSoundInstanceMixin {
	@Shadow
	@Final
	private Entity entity;

	@Inject(method = "<init>", at = @At("TAIL"))
	void init(CallbackInfo ci) {
		this.setW(((Entity4) this.entity).getW());
	}

	@Definition(id = "z", field = "Lnet/minecraft/client/resources/sounds/RidingEntitySoundInstance;z:D")
	@Expression("this.z = @(?)")
	@Inject(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tick(CallbackInfo ci) {
		this.setW(((Entity4) this.entity).getW());
	}
}
