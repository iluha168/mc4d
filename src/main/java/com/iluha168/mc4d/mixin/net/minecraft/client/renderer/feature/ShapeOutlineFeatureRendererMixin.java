package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.feature;

import com.iluha168.mc4d.api.net.minecraft.world.phys.shapes.VoxelShape4;
import net.minecraft.client.renderer.feature.ShapeOutlineFeatureRenderer;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ShapeOutlineFeatureRenderer.class)
class ShapeOutlineFeatureRendererMixin {
	@Redirect(method = "buildGroup", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/VoxelShape;forAllEdges(Lnet/minecraft/world/phys/shapes/Shapes$DoubleLineConsumer;)V"
	))
	void buildGroup(VoxelShape shape, Shapes.DoubleLineConsumer consumer) {
		((VoxelShape4) shape).forAllEdges((x1, y1, z1, w1, x2, y2, z2, w2) -> {
			// TODO: use w1 and w2 in 4D renderer
			if (x1 == x2 && y1 == y2 && z1 == z2) {
				return; // Edges along W have no 3D length. Prevent division by zero in normalize
			}
			consumer.consume(x1, y1, z1, x2, y2, z2);
		});
	}
}
