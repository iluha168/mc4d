package com.iluha168.mc4d.mixin.net.minecraft.world.level;

import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.level.CollisionGetter4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

@Mixin(CollisionGetter.class)
interface CollisionGetterMixin extends CollisionGetter4 {
	@Overwrite
	@Deprecated
	default boolean noCollision(double x, double z, AABB aabb) {
		throw Err4.arguments2("CollisionGetter4#noCollision");
	}

	@Overwrite
	@Deprecated
	default boolean noCollision(double x, double z, AABB aabb, boolean alwaysCollideWithFluids) {
		throw Err4.arguments2("CollisionGetter4#noCollision");
	}

	@Redirect(method = "noBorderCollision(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Z", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/CollisionGetter;noBorderCollision(DDLnet/minecraft/world/phys/AABB;)Z"
	))
	default boolean noBorderCollision_entity(CollisionGetter instance, double x, double z, AABB aabb, @Local(argsOnly = true, name = "entity") Entity entity) {
		return ((CollisionGetter4) instance).noBorderCollision(x, z, ((Entity4) entity).getW(), aabb);
	}
	@Overwrite
	@Deprecated
	default boolean noBorderCollision(double x, double z, AABB aabb) {
		throw Err4.arguments2("CollisionGetter4#noBorderCollision");
	}

	@Overwrite
	@Deprecated
	private @Nullable VoxelShape borderCollision(double x, double z, AABB box) {
		throw Err4.arguments2("CollisionGetter4#borderCollision");
	}

	@Redirect(method = "clipIncludingBorder", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/Direction;getApproximateNearest(DDD)Lnet/minecraft/core/Direction;"
	))
	default Direction clipIncludingBorder(double dx, double dy, double dz, @Local(name = "delta") Vec3 delta) {
		return Direction4.getApproximateNearest(dx, dy, dz, ((Vec4) delta).w);
	}

	@Overwrite
	@Deprecated
	default Optional<Vec3> findFreePosition(@Nullable Entity source, VoxelShape allowedCenters, Vec3 preferredCenter, double sizeX, double sizeY, double sizeZ) {
		throw Err4.arguments3("CollisionGetter4#findFreePosition");
	}
}
