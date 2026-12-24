package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.feature.treedecorators;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.feature.treedecorators.ShelfMushroomDecorator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(ShelfMushroomDecorator.class)
class ShelfMushroomDecoratorMixin {
	@Overwrite
	private static Direction[] pickTwoPerpendicularDirections(RandomSource random) {
		// Vanilla picks one side of the trunk per horizontal axis, but in 4D, it is more like pickThreePerpendicularDirections, eh?
		return Util.shuffledCopy(new Direction[]{
			random.nextBoolean() ? Direction.EAST : Direction.WEST,
			random.nextBoolean() ? Direction.SOUTH : Direction.NORTH,
			random.nextBoolean() ? Direction4.ANA : Direction4.KATA
		}, random).toArray(Direction[]::new);
	}

	@Overwrite
	private static Direction[] perpendicularToFallenLog(List<BlockPos> logs) {
		final BlockPos first = logs.getFirst();
		final BlockPos last = logs.getLast();
		final Direction alongLog = Vec4i.getW(first) != Vec4i.getW(last) ? Direction4.ANA
			: first.getX() != last.getX() ? Direction.EAST
			: Direction.SOUTH;
		return Direction4.as(alongLog).getHorizontalPerpendiculars();
	}

	@Redirect(method = "mushroomPosFor", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"
	))
	private static BlockPos mushroomPosFor(BlockPos logPos, int x, int y, int z, @Local(argsOnly = true, name = "facing") Direction facing) {
		return ((BlockPos4) logPos).offset(x, y, z, Direction4.as(facing).getStepW());
	}
}
