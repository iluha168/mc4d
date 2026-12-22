package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.blockentity;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.MovingBlockRenderState4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.block.piston.PistonMovingBlockEntity4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.PistonHeadRenderer;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PistonHeadRenderer.class)
class PistonHeadRendererMixin {
	// TODO extractRenderState state.wOffset when 4D renderer
	@ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/world/level/block/piston/PistonMovingBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/PistonHeadRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/blockentity/PistonHeadRenderer;createMovingBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Holder;Lnet/minecraft/client/multiplayer/ClientLevel;)Lnet/minecraft/client/renderer/block/MovingBlockRenderState;"
	))
	MovingBlockRenderState extractRenderState(
		MovingBlockRenderState block,
		@Local(argsOnly = true, name = "blockEntity") PistonMovingBlockEntity blockEntity,
		@Local(argsOnly = true, name = "partialTicks") float partialTicks,
		@Local(argsOnly = true, name = "cameraPosition") Vec3 cameraPosition
	) {
		double cameraW = ((Vec4) cameraPosition).w;
		if (!block.blockPos.equals(blockEntity.getBlockPos())) { // "Not piston base" check
			// "Move" the camera so that W-ranged block model is accurate for moving blocks.
			final double movedW = Vec4i.getW(blockEntity.getBlockPos()) + ((PistonMovingBlockEntity4) blockEntity).getWOff(partialTicks);
			cameraW -= movedW - Vec4i.getW(block.blockPos);
		}
		((MovingBlockRenderState4) block).setCameraW(cameraW);
		return block;
	}

	@WrapWithCondition(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/PistonHeadRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitMovingBlock(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/block/MovingBlockRenderState;I)V"
	))
	boolean submit(SubmitNodeCollector instance, PoseStack poseStack, MovingBlockRenderState block, int outlineColor) {
		// Do not render outside camera slice.
		final double localW = ((MovingBlockRenderState4) block).cameraW() - Vec4i.getW(block.blockPos);
		return 0.0 <= localW && localW < 1.0;
	}

	@Redirect(method = "getRenderBoundingBox(Lnet/minecraft/world/level/block/piston/PistonMovingBlockEntity;)Lnet/minecraft/world/phys/AABB;", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/phys/AABB;INFINITE:Lnet/minecraft/world/phys/AABB;",
		opcode = Opcodes.GETSTATIC
	))
	AABB getRenderBoundingBox() {
		return AABB4.INFINITE;
	}
}
