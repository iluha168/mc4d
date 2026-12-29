package com.iluha168.mc4d.mixin.net.minecraft.world.level;

import com.iluha168.mc4d.api.net.minecraft.world.level.CollisionGetter4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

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

	@Overwrite
	@Deprecated
	default Optional<Vec3> findFreePosition(@Nullable Entity source, VoxelShape allowedCenters, Vec3 preferredCenter, double sizeX, double sizeY, double sizeZ) {
		throw Err4.arguments3("CollisionGetter4#findFreePosition");
	}
}
