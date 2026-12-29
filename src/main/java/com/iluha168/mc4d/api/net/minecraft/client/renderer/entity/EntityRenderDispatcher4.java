package com.iluha168.mc4d.api.net.minecraft.client.renderer.entity;

import com.iluha168.mc4d.util.Err4;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;

/**
 * Implemented by {@link net.minecraft.client.renderer.entity.EntityRenderDispatcher}.
 */
public interface EntityRenderDispatcher4 {
	default <E extends Entity> boolean shouldRender(E entity, Frustum culler, double camX, double camY, double camZ, double camW, float partialTicks) { throw Err4.unimplemented(); }

	default <S extends EntityRenderState> void submit(
		S renderState, CameraRenderState camera, double x, double y, double z, double w, PoseStack poseStack, SubmitNodeCollector submitNodeCollector
	) { throw Err4.unimplemented(); }
}
