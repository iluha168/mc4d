package com.iluha168.mc4d.mixin.net.minecraft.advancements.predicates.entity;

import com.iluha168.mc4d.api.net.minecraft.advancements.predicates.LocationPredicate4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.entity.EntityLocationPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityLocationPredicate.class)
class EntityLocationPredicateMixin {
	@Redirect(method = "matches(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;)Z", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/advancements/predicates/LocationPredicate;matches(Lnet/minecraft/server/level/ServerLevel;DDD)Z"
	))
	boolean matches(LocationPredicate predicate, ServerLevel level, double x, double y, double z, @Local(argsOnly = true, name = "entity") Entity entity) {
		return LocationPredicate4.as(predicate).matches(level, x, y, z, ((Entity4) entity).getW());
	}
}
