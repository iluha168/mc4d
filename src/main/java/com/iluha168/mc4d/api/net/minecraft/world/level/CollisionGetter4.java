package com.iluha168.mc4d.api.net.minecraft.world.level;

import com.iluha168.mc4d.api.net.minecraft.world.level.border.WorldBorder4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * All implementations of {@link net.minecraft.world.level.CollisionGetter} also implement {@link CollisionGetter4}.
 */
// TODO: implement by everything that implements CollisionGetter
public interface CollisionGetter4 {
	@Nullable BlockGetter getChunkForCollisions(int chunkX, int chunkZ, int chunkW);

	default boolean noCollision(double x, double z, double w, AABB aabb) {
		return this.noCollision(x, z, w, aabb, false);
	}
	default boolean noCollision(double x, double z, double w, AABB aabb, boolean alwaysCollideWithFluids) {
		final CollisionGetter This = (CollisionGetter) this;
		return This.noBlockCollision(null, aabb, alwaysCollideWithFluids) && This.noEntityCollision(null, aabb) && this.noBorderCollision(x, z, w, aabb);
	}

	default boolean noBorderCollision(double x, double z, double w, AABB aabb) {
		final VoxelShape borderShape = this.borderCollision(x, z, w, aabb);
		return borderShape == null || !Shapes.joinIsNotEmpty(borderShape, Shapes.create(aabb), BooleanOp.AND);
	}

	private @Nullable VoxelShape borderCollision(double x, double z, double w, AABB box) {
		final WorldBorder worldBorder = ((CollisionGetter) this).getWorldBorder();
		return ((WorldBorder4) worldBorder).isInsideCloseToBorder(x, z, w, box) ? worldBorder.getCollisionShape() : null;
	}

	default Optional<Vec3> findFreePosition(
		@Nullable Entity source, VoxelShape allowedCenters, Vec3 preferredCenter,
		double sizeX, double sizeY, double sizeZ, double sizeW
	) {
		if (allowedCenters.isEmpty()) {
			return Optional.empty();
		}
		final CollisionGetter This = (CollisionGetter) this;
		final AABB searchArea = ((AABB4) allowedCenters.bounds()).inflate(sizeX, sizeY, sizeZ, sizeW);
		@SuppressWarnings("ConstantValue") final VoxelShape expandedCollisions = StreamSupport
			.stream(This.getBlockCollisions(source, searchArea).spliterator(), false)
			.filter(shape -> This.getWorldBorder() == null || This.getWorldBorder().isWithinBounds(shape.bounds()))
			.flatMap(shape -> shape.toAabbs().stream())
			.map(aabb -> (AABB) ((AABB4) aabb).inflate(sizeX / 2.0, sizeY / 2.0, sizeZ / 2.0, sizeW / 2.0))
			.map(Shapes::create)
			.reduce(Shapes.empty(), Shapes::or);
		final VoxelShape freeSpots = Shapes.join(allowedCenters, expandedCollisions, BooleanOp.ONLY_FIRST);
		return freeSpots.closestPointTo(preferredCenter);
	}
}
