package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.foliageplacers.PoplarFoliagePlacer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PoplarFoliagePlacer.class)
abstract class PoplarFoliagePlacerMixin implements FoliagePlacer4 {
	@Shadow
	@Final
	private float sideHoleChance;

	@Shadow
	protected abstract boolean shouldRowBePartialRhombusShape(int foliageHeight, int y);

	@Definition(id = "dz", local = @Local(type = int.class, name = "dz"))
	@Definition(id = "currentRadius", local = @Local(type = int.class, name = "currentRadius", argsOnly = true))
	@Expression("dz = @(-currentRadius)")
	@ModifyExpressionValue(method = "replaceLeavesWithLog", at = @At("MIXINEXTRAS:EXPRESSION"))
	private int replaceLeavesWithLog_dw(int negCurrentRadius, @Share("dw") LocalIntRef dw) {
		dw.set(negCurrentRadius);
		return negCurrentRadius;
	}
	@Definition(id = "dz", local = @Local(type = int.class, name = "dz"))
	@Expression("? = dz + @(1)")
	@ModifyExpressionValue(method = "replaceLeavesWithLog", at = @At("MIXINEXTRAS:EXPRESSION"))
	private int replaceLeavesWithLog_incrementDw(
		int one,
		@Local(argsOnly = true, name = "currentRadius") int currentRadius,
		@Local(name = "offset") int offset,
		@Share("dw") LocalIntRef dw
	) {
		dw.set(dw.get() + 1);
		if (dw.get() <= currentRadius + offset) return 0;
		dw.set(-currentRadius);
		return 1;
	}
	@Redirect(method = "replaceLeavesWithLog", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/feature/foliageplacers/PoplarFoliagePlacer;getCornerBlocksToCutForRhombusShape(IIIZZ)I"
	))
	private int replaceLeavesWithLog_getCornerBlocksToCutForRhombusShape(
		PoplarFoliagePlacer instance, int dx, int dz, int currentRadius, boolean shouldRowBePartialRhombusShape, boolean flipRhombusShape, @Share("dw") LocalIntRef dw
	) {
		return this.getCornerBlocksToCutForRhombusShape(dx, dz, dw.get(), currentRadius, shouldRowBePartialRhombusShape, flipRhombusShape);
	}
	@Redirect(method = "replaceLeavesWithLog", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/feature/foliageplacers/PoplarFoliagePlacer;isWithinRhombusShape(IIIII)Z"
	))
	private boolean replaceLeavesWithLog_isWithinRhombusShape(
		int currentRadius, int absDx, int absDz, int cornerBlocksToCutForRhombusShape, int additionalSideRemoval, @Share("dw") LocalIntRef dw
	) {
		final int absDw = Mth.abs(dw.get());
		return isWithinRhombusShape(currentRadius, absDx, absDz, absDw, cornerBlocksToCutForRhombusShape, additionalSideRemoval);
	}
	@Definition(id = "currentRadius", local = @Local(type = int.class, name = "currentRadius", argsOnly = true))
	@Expression("currentRadius - ? >= 4")
	@ModifyExpressionValue(method = "replaceLeavesWithLog", at = @At("MIXINEXTRAS:EXPRESSION"))
	private boolean replaceLeavesWithLog_isOnAxis(
		boolean original,
		@Local(argsOnly = true, name = "currentRadius") int currentRadius,
		@Local(name = "absDx") int absDx,
		@Local(name = "absDz") int absDz,
		@Share("dw") LocalIntRef dw
	) {
		final int absDw = Mth.abs(dw.get());
		return absDw == 0 && original || absDx == 0 && absDz == 0 && currentRadius - absDw >= 4;
	}
	@Redirect(method = "replaceLeavesWithLog", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;setWithOffset(Lnet/minecraft/core/Vec3i;III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	private BlockPos.MutableBlockPos replaceLeavesWithLog_setWithOffset(BlockPos.MutableBlockPos instance, Vec3i pos, int x, int y, int z, @Share("dw") LocalIntRef dw) {
		return ((BlockPos4.MutableBlockPos) instance).setWithOffset(pos, x, y, z, dw.get());
	}
	@ModifyExpressionValue(method = "replaceLeavesWithLog", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/Direction;fromAxisAndDirection(Lnet/minecraft/core/Direction$Axis;Lnet/minecraft/core/Direction$AxisDirection;)Lnet/minecraft/core/Direction;"
	))
	private Direction replaceLeavesWithLog_direction(Direction original, @Share("dw") LocalIntRef dw) {
		return dw.get() == 0 ? original : Direction4.ANA;
	}

	@Definition(id = "dz", local = @Local(type = int.class, name = "dz"))
	@Definition(id = "currentRadius", local = @Local(type = int.class, name = "currentRadius", argsOnly = true))
	@Expression("dz = @(-currentRadius)")
	@ModifyExpressionValue(method = "placeLeavesRow", at = @At("MIXINEXTRAS:EXPRESSION"))
	private int placeLeavesRow_dw(int negCurrentRadius, @Share("dw") LocalIntRef dw) {
		dw.set(negCurrentRadius);
		return negCurrentRadius;
	}
	@Definition(id = "dz", local = @Local(type = int.class, name = "dz"))
	@Expression("dz = dz + @(1)")
	@ModifyExpressionValue(method = "placeLeavesRow", at = @At("MIXINEXTRAS:EXPRESSION"))
	private int placeLeavesRow_incrementDw(
		int one,
		@Local(argsOnly = true, name = "currentRadius") int currentRadius,
		@Local(name = "offset") int offset,
		@Share("dw") LocalIntRef dw
	) {
		dw.set(dw.get() + 1);
		if (dw.get() <= currentRadius + offset) return 0;
		dw.set(-currentRadius);
		return 1;
	}
	@Redirect(method = "placeLeavesRow", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/feature/foliageplacers/PoplarFoliagePlacer;shouldSkipLocation(Lnet/minecraft/util/RandomSource;IIIIZIZ)Z"
	))
	private boolean placeLeavesRow_shouldSkipLocation(
		PoplarFoliagePlacer instance, RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk, int foliageHeight, boolean flipRhombusShape,
		@Share("dw") LocalIntRef dw
	) {
		return this.shouldSkipLocation(random, dx, y, dz, dw.get(), currentRadius, foliageHeight, flipRhombusShape);
	}
	@Redirect(method = "placeLeavesRow", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;setWithOffset(Lnet/minecraft/core/Vec3i;III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	private BlockPos.MutableBlockPos placeLeavesRow_setWithOffset(BlockPos.MutableBlockPos instance, Vec3i pos, int x, int y, int z, @Share("dw") LocalIntRef dw) {
		return ((BlockPos4.MutableBlockPos) instance).setWithOffset(pos, x, y, z, dw.get());
	}

	@Overwrite
	@Deprecated
	private boolean shouldSkipLocation(
		RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk, int foliageHeight, boolean flipRhombusShape
	) {
		throw Err4.arguments3(null);
	}
	@Unique
	private boolean shouldSkipLocation(
		RandomSource random, int dx, int y, int dz, int dw, int currentRadius, int foliageHeight, boolean flipRhombusShape
	) {
		final boolean shouldRowBePartialRhombusShape = this.shouldRowBePartialRhombusShape(foliageHeight, y);
		final int cornerBlocksToCutForRhombusShape = this.getCornerBlocksToCutForRhombusShape(dx, dz, dw, currentRadius, shouldRowBePartialRhombusShape, flipRhombusShape);
		final int absDx = Mth.abs(dx);
		final int absDz = Mth.abs(dz);
		final int absDw = Mth.abs(dw);
		final boolean isRhombusEdgeBlock = absDx == currentRadius || absDz == currentRadius || absDw == currentRadius;
		if (shouldRowBePartialRhombusShape && isRhombusEdgeBlock) {
			return true;
		}

		final int additionalSideRemoval = random.nextFloat() <= this.sideHoleChance ? 1 : 0;
		return !isWithinRhombusShape(currentRadius, absDx, absDz, absDw, cornerBlocksToCutForRhombusShape, additionalSideRemoval);
	}

	@Override
	public boolean shouldSkipLocationSigned(RandomSource random, int dx, int y, int dz, int dw, int currentRadius, boolean doubleTrunk) {
		throw new IllegalStateException("Overridden method needs more context");
	}

	@Override
	public boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int dw, int currentRadius, boolean doubleTrunk) {
		throw new IllegalStateException("Overridden method needs more context");
	}

	@Overwrite
	@Deprecated
	private int getCornerBlocksToCutForRhombusShape(int dx, int dz, int currentRadius, boolean shouldRowBePartialRhombusShape, boolean flipRhombusShape) {
		throw Err4.arguments2(null);
	}
	@Unique
	private int getCornerBlocksToCutForRhombusShape(int dx, int dz, int dw, int currentRadius, boolean shouldRowBePartialRhombusShape, boolean flipRhombusShape) {
		final boolean isSmallCornerOfShape = flipRhombusShape
			? isLeftTopCornerOrRightLowerCorner(dx, dz, dw)
			: isLeftLowerCornerOrRightTopCorner(dx, dz, dw);
		return isSmallCornerOfShape ? currentRadius - 1 : (shouldRowBePartialRhombusShape ? currentRadius + 1 : currentRadius);
	}

	@Overwrite
	@Deprecated
	private static boolean isWithinRhombusShape(int currentRadius, int absDx, int absDz, int cornerBlocksToCutForRhombusShape, int additionalSideRemoval) {
		throw Err4.arguments2(null);
	}
	@Unique
	private static boolean isWithinRhombusShape(int currentRadius, int absDx, int absDz, int absDw, int cornerBlocksToCutForRhombusShape, int additionalSideRemoval) {
		return absDx + absDz + absDw <= currentRadius * 2 - (cornerBlocksToCutForRhombusShape + additionalSideRemoval);
	}

	@Overwrite
	@Deprecated
	private static boolean isLeftLowerCornerOrRightTopCorner(int dx, int dz) {
		throw Err4.arguments2(null);
	}
	@Unique
	private static boolean isLeftLowerCornerOrRightTopCorner(int dx, int dz, int dw) {
		return dx * dz < 0 || dz * dw < 0 || dw * dx < 0;
	}

	@Overwrite
	@Deprecated
	private static boolean isLeftTopCornerOrRightLowerCorner(int dx, int dz) {
		throw Err4.arguments2(null);
	}
	@Unique
	private static boolean isLeftTopCornerOrRightLowerCorner(int dx, int dz, int dw) {
		return dx * dz > 0 || dz * dw > 0 || dw * dx > 0;
	}
}
