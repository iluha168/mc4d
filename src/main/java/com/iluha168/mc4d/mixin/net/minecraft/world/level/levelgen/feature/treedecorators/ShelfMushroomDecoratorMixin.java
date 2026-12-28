package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.feature.treedecorators;

import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.feature.treedecorators.ShelfMushroomDecorator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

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
}
