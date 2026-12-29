package com.iluha168.mc4d.api.net.minecraft.client.renderer.entity;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * Implemented by {@link net.minecraft.client.renderer.entity.EntityRenderer}.
 */
public interface EntityRenderer4<T extends Entity, S extends EntityRenderState> {
	default boolean shouldRender(T entity, Frustum culler, double camX, double camY, double camZ, double camW, float partialTicks) { throw Err4.unimplemented(); }

	default AABB getBoundingBoxForCulling4(T entity, float partialTicks) { throw Err4.unimplemented(); }
}
