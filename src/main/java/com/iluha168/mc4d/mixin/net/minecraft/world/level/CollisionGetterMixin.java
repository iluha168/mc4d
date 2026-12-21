package com.iluha168.mc4d.mixin.net.minecraft.world.level;

import com.iluha168.mc4d.api.net.minecraft.world.level.CollisionGetter4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.Optional;

@Mixin(CollisionGetter.class)
interface CollisionGetterMixin extends CollisionGetter4 {
	// TODO clipIncludingBorder

	@Overwrite
	@Deprecated
	default Optional<Vec3> findFreePosition(@Nullable Entity source, VoxelShape allowedCenters, Vec3 preferredCenter, double sizeX, double sizeY, double sizeZ) {
		throw Err4.arguments3("CollisionGetter4#findFreePosition");
	}
}
