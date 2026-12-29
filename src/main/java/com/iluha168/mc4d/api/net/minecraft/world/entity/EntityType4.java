package com.iluha168.mc4d.api.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityType;

/**
 * Implemented by {@link EntityType}.
 */
public interface EntityType4<T extends Entity> {
	default AABB4 getSpawnAABB(double x, double y, double z, double w) { throw Err4.unimplemented(); }

	/**
	 * Implemented by {@link EntityType.Builder}.
	 */
	interface Builder<T extends Entity> {
		default EntityType.Builder<T> attach(EntityAttachment attachment, float x, float y, float z, float w) { throw Err4.unimplemented(); }
	}
}
