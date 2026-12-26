package com.iluha168.mc4d.mixin.net.minecraft.gametest.framework;

import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.gametest.framework.GameTestEntityBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameTestEntityBuilder.class)
class GameTestEntityBuilderMixin {
	// TODO rotation

	@Inject(method = "spawn()Lnet/minecraft/world/entity/Entity;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setYRot(F)V"
	))
	void spawn_setYRot(CallbackInfoReturnable<Entity> cir, @Local(name = "entity") Entity entity) {
		final Entity4 entity4 = (Entity4) entity;
		entity4.setWRot(0.0F);
		entity4.setVRot(0.0F);
	}
	@Redirect(method = "spawn()Lnet/minecraft/world/entity/Entity;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;snapTo(DDDFF)V"
	))
	void spawn_snapTo(Entity entity, double x, double y, double z, float yRot, float xRot, @Local(name = "absoluteVec") Vec3 absoluteVec) {
		final Entity4 entity4 = (Entity4) entity;
		entity4.snapTo(x, y, z, ((Vec4) absoluteVec).w, yRot, xRot, entity4.getWRot(), entity4.getVRot()); // TODO real wRot field
	}
	@Redirect(method = "spawn()Lnet/minecraft/world/entity/Entity;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setYBodyRot(F)V"
	))
	void spawn_setYBodyRot(Entity entity, float yBodyRot) {
		final Entity4 entity4 = (Entity4) entity;
		entity4.setYBodyRot(yBodyRot, entity4.getWRot()); // TODO real wRot field
	}
	@Redirect(method = "spawn()Lnet/minecraft/world/entity/Entity;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setYHeadRot(F)V"
	))
	void spawn_setYHeadRot(Entity entity, float yHeadRot) {
		final Entity4 entity4 = (Entity4) entity;
		entity4.setYHeadRot(yHeadRot, entity4.getWRot()); // TODO real wRot field
	}
}
