package com.iluha168.mc4d.mixin.net.minecraft.client.renderer;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.MovingBlockRenderState4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.entity.EntityRenderDispatcher4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.entity.state.EntityRenderState4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.shapes.VoxelShape4;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelRenderer.class)
class LevelRendererMixin {
	@Shadow
	@Final
	LevelRenderState levelRenderState;

	@Redirect(method = "submitEntities", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"
	))
	<S extends EntityRenderState> void submitEntities(
		EntityRenderDispatcher instance, S renderState, CameraRenderState camera, double x, double y, double z, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
		@Local(name = "cameraPos") Vec3 cameraPos
	) {
		((EntityRenderDispatcher4) instance).submit(
			renderState, camera,
			x, y, z, ((EntityRenderState4) renderState).w() - ((Vec4) cameraPos).w,
			poseStack, submitNodeCollector
		);
	}

	// TODO submitBlockEntities when 4D renderer

	// TODO submitBlockDestroyAnimation when 4D renderer

	@WrapWithCondition(method = "submitTransientBlocks", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitMovingBlock(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/block/MovingBlockRenderState;I)V"
	))
	boolean submitTransientBlocks(
		SubmitNodeCollector instance, PoseStack poseStack, MovingBlockRenderState block, int outlineColor,
		@Local(name = "cameraPos") Vec3 cameraPos
	) {
		final double cameraW = ((Vec4) cameraPos).w;
		((MovingBlockRenderState4) block).setCameraW(cameraW);
		// Do not render outside camera slice.
		final double localW = cameraW - Vec4i.getW(block.blockPos);
		return 0.0 <= localW && localW < 1.0;
	}

	// TODO submitBlockOutline when 4D renderer

	@ModifyArg(method = "submitHitOutline", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitShapeOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/client/renderer/rendertype/RenderType;IFZ)V"
	))
	VoxelShape submitHitOutline(VoxelShape shape, @Local(argsOnly = true, name = "state") BlockOutlineRenderState state) {
		// Grab the 3D slice of the 4D shape to not render edges outside camera's slice.
		final double camW = ((Vec4) this.levelRenderState.cameraRenderState.pos).w;
		return ((VoxelShape4) shape).sliceW(camW - Vec4i.getW(state.pos()));
	}
}
