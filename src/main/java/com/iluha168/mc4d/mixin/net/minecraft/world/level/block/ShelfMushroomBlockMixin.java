package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.world.level.block.Block4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.shapes.VoxelShape4;
import net.minecraft.world.level.block.ShelfMushroomBlock;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ShelfMushroomBlock.class)
class ShelfMushroomBlockMixin {
	@Redirect(method = "lambda$static$0", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/Block;column(DDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"
	))
	private static VoxelShape SHAPES_column(double sizeX, double sizeZ, double minY, double maxY) {
		return Block4.column(sizeX, sizeZ, sizeX, minY, maxY);
	}
	@Redirect(method = "lambda$static$0", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/VoxelShape;move(DDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"
	))
	private static VoxelShape SHAPES_move(VoxelShape shape, double dx, double dy, double dz) {
		return ((VoxelShape4) shape).move(dx, dy, dz, dx);
	}
}
