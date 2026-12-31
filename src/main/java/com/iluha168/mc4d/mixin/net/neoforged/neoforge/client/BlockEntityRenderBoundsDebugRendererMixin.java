package com.iluha168.mc4d.mixin.net.neoforged.neoforge.client;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.BlockEntityRenderBoundsDebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityRenderBoundsDebugRenderer.class)
class BlockEntityRenderBoundsDebugRendererMixin {
	@ModifyExpressionValue(method = "onSubmitCustomGeometry", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/Shapes;create(Lnet/minecraft/world/phys/AABB;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
	))
	private static VoxelShape onSubmitCustomGeometry(VoxelShape shape, @Local(name = "offset") Vec3 offset) {
		return shape.sliceW(-((Vec4) offset).w);
	}
}
