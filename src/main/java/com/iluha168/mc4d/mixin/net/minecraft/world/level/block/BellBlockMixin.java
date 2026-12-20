package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.world.level.block.Block4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BellBlock.class)
public class BellBlockMixin {
	@Redirect(method = "<clinit>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/Block;cube(DDD)Lnet/minecraft/world/phys/shapes/VoxelShape;",
		ordinal = 0
	))
	private static VoxelShape SHAPE_FLOOR(double sizeX, double sizeY, double sizeZ) {
		return Block4.cube(sizeX, sizeY, sizeZ, sizeX);
	}
	@Redirect(method = "<clinit>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/Block;column(DDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;",
		ordinal = 0
	))
	private static VoxelShape SHAPE_DOUBLE_WALL(double sizeX, double sizeZ, double minY, double maxY) {
		return Block4.column(sizeX, sizeZ, sizeX, minY, maxY);
	}

	@ModifyVariable(method = "getStateForPlacement", at = @At("STORE"), name = "doubleAttached")
	boolean getStateForPlacement(
		boolean doubleAttached,
		@Local(name = "level") Level level,
		@Local(name = "pos") BlockPos pos,
		@Local(name = "axis") Direction.Axis axis
	) {
		if (doubleAttached || axis != Direction4.Axis.W) {
			return doubleAttached;
		}
		final BlockPos4 pos4 = (BlockPos4) pos;
		final BlockPos kata = pos4.kata();
		final BlockPos ana = pos4.ana();
		return level.getBlockState(kata).isFaceSturdy(level, kata, Direction4.ANA)
			&& level.getBlockState(ana).isFaceSturdy(level, ana, Direction4.KATA);
	}
}
