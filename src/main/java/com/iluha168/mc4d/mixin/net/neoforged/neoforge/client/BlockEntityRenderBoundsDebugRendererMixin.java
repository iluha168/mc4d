package com.iluha168.mc4d.mixin.net.neoforged.neoforge.client;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.shapes.VoxelShape4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.BlockEntityRenderBoundsDebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockEntityRenderBoundsDebugRenderer.class)
class BlockEntityRenderBoundsDebugRendererMixin {
	@Redirect(method = "lambda$onExtractLevelRenderState$0", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;move(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB onExtractLevelRenderState(AABB instance, double xa, double ya, double za, @Local(name = "pos") BlockPos pos) {
		return ((AABB4) instance).move(xa, ya, za, -Vec4i.getW(pos));
	}

	@ModifyExpressionValue(method = "onSubmitCustomGeometry", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/Shapes;create(Lnet/minecraft/world/phys/AABB;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
	))
	private static VoxelShape onSubmitCustomGeometry(VoxelShape shape, @Local(name = "offset") Vec3 offset) {
		return ((VoxelShape4) shape).sliceW(-((Vec4) offset).w);
	}
}
