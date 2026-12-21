package com.iluha168.mc4d.api.net.minecraft.world.level;

import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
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
public interface CollisionGetter4 {
	// TODO: implement by everything that implements CollisionGetter
	@Nullable BlockGetter getChunkForCollisions(int chunkX, int chunkZ, int chunkW);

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
