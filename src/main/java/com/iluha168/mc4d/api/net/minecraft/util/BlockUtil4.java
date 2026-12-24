package com.iluha168.mc4d.api.net.minecraft.util;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import net.minecraft.core.BlockPos;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

import java.util.Locale;

/**
 * Implemented by {@link BlockUtil}.
 */
public interface BlockUtil4 {
	// TODO getLargestRectangleAround

	static int clampedPackDifferenceInPosition(
		@NonNull BlockPos pos, @NonNull BlockPos testPos,
		int xRadius, int yRadius, int zRadius, int wRadius
	) {
		return packDifferenceInPositionInternal(
			Mth.clamp(xRadius, 0, BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS),
			Mth.clamp(yRadius, 0, BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS),
			Mth.clamp(zRadius, 0, BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS),
			Mth.clamp(wRadius, 0, BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS),
			Mth.clamp(testPos.getX() - pos.getX(), -BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS, BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS),
			Mth.clamp(testPos.getY() - pos.getY(), -BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS, BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS),
			Mth.clamp(testPos.getZ() - pos.getZ(), -BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS, BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS),
			Mth.clamp(Vec4i.getW(testPos) - Vec4i.getW(pos), -BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS, BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS)
		);
	}

	static int packDifferenceInPosition(BlockPos pos, BlockPos testPos, int xRadius, int yRadius, int zRadius, int wRadius) {
		if (xRadius <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS
		 && yRadius <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS
		 && zRadius <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS
		 && wRadius <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS
		) {
			final int xDiff = checkDifferenceInBounds(testPos.getX(), pos.getX());
			final int yDiff = checkDifferenceInBounds(testPos.getY(), pos.getY());
			final int zDiff = checkDifferenceInBounds(testPos.getZ(), pos.getZ());
			final int wDiff = checkDifferenceInBounds(Vec4i.getW(testPos), Vec4i.getW(pos));
			return packDifferenceInPositionInternal(xRadius, yRadius, zRadius, wRadius, xDiff, yDiff, zDiff, wDiff);
		} else {
			throw new IllegalArgumentException("The radius cannot be larger than 127 when packing the difference between two positions");
		}
	}

	private static int packDifferenceInPositionInternal(
		int xRadius, int yRadius, int zRadius, int wRadius,
		int xDiff, int yDiff, int zDiff, int wDiff
	) {
		// Lucky it still fits in an int, phew!
		return (wDiff + wRadius & 0xFF) << 24 | (xDiff + xRadius & 0xFF) << 16 | (yDiff + yRadius & 0xFF) << 8 | zDiff + zRadius & 0xFF;
	}

	private static int checkDifferenceInBounds(int from, int to) {
		int difference = from - to;
		if (difference <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS && difference >= -BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS) {
			return difference;
		} else {
			throw new IllegalArgumentException(String.format(Locale.ROOT, "The difference must be within [%s,%s]", BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS, -BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS));
		}
	}

	static @NonNull BlockPos unpackDifferenceInPosition(@NonNull BlockPos pos, int packedDiff, int xRadius, int yRadius, int zRadius, int wRadius) {
		if (xRadius <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS
			&& yRadius <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS
			&& zRadius <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS
			&& wRadius <= BlockUtil.MAX_POSITION_DIFFERENCE_PACKING_RADIUS
		) {
			final int xDiff = (packedDiff >> 16 & 0xFF) - xRadius;
			final int yDiff = (packedDiff >> 8 & 0xFF) - yRadius;
			final int zDiff = (packedDiff & 0xFF) - zRadius;
			final int wDiff = (packedDiff >> 24 & 0xFF) - wRadius;
			return ((BlockPos4) pos).offset(xDiff, yDiff, zDiff, wDiff);
		} else {
			throw new IllegalArgumentException("The radius cannot be larger than 127 when unpacking the difference between two positions.");
		}
	}
}
