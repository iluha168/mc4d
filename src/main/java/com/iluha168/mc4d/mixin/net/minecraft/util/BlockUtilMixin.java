package com.iluha168.mc4d.mixin.net.minecraft.util;

import com.iluha168.mc4d.api.net.minecraft.util.BlockUtil4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.BlockUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(BlockUtil.class)
class BlockUtilMixin implements BlockUtil4 {
	// TODO getLargestRectangleAround

	@Overwrite
	@Deprecated
	public static BlockUtil.FoundRectangle getLargestRectangleAround(BlockPos center, Direction.Axis axis1, int limit1, Direction.Axis axis2, int limit2, Predicate<BlockPos> test) {
		throw Err4.return3(null);
	}

	@Overwrite
	@Deprecated
	public static int clampedPackDifferenceInPosition(BlockPos pos, BlockPos testPos, int xRadius, int yRadius, int zRadius) {
		throw Err4.arguments3("BlockUtil4#clampedPackDifferenceInPosition");
	}

	@Overwrite
	@Deprecated
	public static int packDifferenceInPosition(BlockPos pos, BlockPos testPos, int xRadius, int yRadius, int zRadius) {
		throw Err4.arguments3("BlockUtil4#packDifferenceInPosition");
	}

	@Overwrite
	@Deprecated
	private static int packDifferenceInPositionInternal(int xRadius, int yRadius, int zRadius, int xDiff, int yDiff, int zDiff) {
		throw Err4.arguments3(null);
	}

	@Overwrite
	@Deprecated
	public static BlockPos unpackDifferenceInPosition(BlockPos pos, int packedDiff, int xRadius, int yRadius, int zRadius) {
		throw Err4.arguments3("BlockUtil4#unpackDifferenceInPosition");
	}

	@Mixin(BlockUtil.FoundRectangle.class)
	static class FoundRectangleMixin {
		@Inject(method = "<init>", at = @At("TAIL"))
		void init(BlockPos minCorner, int axis1Size, int axis2Size, CallbackInfo ci) {
			throw Err4.return3(null);
		}
	}
}
