package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.blockentity;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.MovingBlockRenderState4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.PistonHeadRenderer;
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
	MovingBlockRenderState extractRenderState(MovingBlockRenderState block, @Local(argsOnly = true, name = "cameraPosition") Vec3 cameraPosition) {
		((MovingBlockRenderState4) block).setCameraW(((Vec4) cameraPosition).w);
		return block;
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
