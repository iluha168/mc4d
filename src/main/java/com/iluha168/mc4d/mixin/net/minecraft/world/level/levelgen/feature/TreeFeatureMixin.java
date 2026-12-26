package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.feature;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.structure.BoundingBox4;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.shapes.DiscreteVoxelShape4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TreeFeature.class)
class TreeFeatureMixin {
	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Definition(id = "r", local = @Local(type = int.class, name = "r"))
	@Expression("z = @(-r)")
	@ModifyExpressionValue(method = "getMaxFreeTreeHeight", at = @At("MIXINEXTRAS:EXPRESSION"))
	private int getMaxFreeTreeHeight_w(int minusR, @Share("w") LocalIntRef w) {
		w.set(minusR);
		return minusR;
	}
	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = z + @(1)")
	@ModifyExpressionValue(method = "getMaxFreeTreeHeight", at = @At("MIXINEXTRAS:EXPRESSION"))
	private int getMaxFreeTreeHeight_incrementW(int one, @Share("w") LocalIntRef w, @Local(name = "r") int r) {
		final int wInc = w.get() + 1;
		if (wInc <= r) {
			w.set(wInc);
			return 0;
		}
		w.set(-r);
		return 1;
	}
	@Redirect(method = "getMaxFreeTreeHeight", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;setWithOffset(Lnet/minecraft/core/Vec3i;III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	private BlockPos.MutableBlockPos getMaxFreeTreeHeight_posW(BlockPos.MutableBlockPos blockPos, Vec3i pos, int x, int y, int z, @Share("w") LocalIntRef w) {
		return ((BlockPos4.MutableBlockPos) blockPos).setWithOffset(pos, x, y, z, w.get());
	}

	@Redirect(method = "lambda$place$5", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/DiscreteVoxelShape;isFull(III)Z"
	))
	private static boolean place_isFull(
		DiscreteVoxelShape instance, int x, int y, int z,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(argsOnly = true, name = "bounds") BoundingBox bounds,
		@Share("w") LocalIntRef w
	) {
		w.set(Vec4i.getW(pos) - ((BoundingBox4) bounds).minW());
		return ((DiscreteVoxelShape4) instance).isFull(x, y, z, w.get());
	}
	@Redirect(method = "lambda$place$5", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/DiscreteVoxelShape;fill(III)V"
	))
	private static void place_fill(DiscreteVoxelShape instance, int x, int y, int z, @Share("w") LocalIntRef w) {
		((DiscreteVoxelShape4) instance).fill(x, y, z, w.get());
	}
	@Redirect(method = "lambda$place$4", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;updateShapeAtEdge(Lnet/minecraft/world/level/LevelAccessor;ILnet/minecraft/world/phys/shapes/DiscreteVoxelShape;III)V"
	))
	private static void place_updateShapeAtEdge(LevelAccessor level, @Block.UpdateFlags int updateMode, DiscreteVoxelShape shape, int startX, int startY, int startZ, @Local(argsOnly = true, name = "bounds") BoundingBox bounds) {
		StructureTemplate4.updateShapeAtEdge(level, updateMode, shape, startX, startY, startZ, ((BoundingBox4) bounds).minW());
	}

	@Redirect(method = "updateLeaves", at = @At(
		value = "NEW",
		target = "(III)Lnet/minecraft/world/phys/shapes/BitSetDiscreteVoxelShape;"
	))
	private static BitSetDiscreteVoxelShape updateLeaves_shape3D(int xSize, int ySize, int zSize) {
		return BitSetDiscreteVoxelShape4.__unsafe_new3D(0, 0, 0);
	}
	@ModifyVariable(method = "updateLeaves", name = "updatedShape", at = @At("STORE"))
	private static DiscreteVoxelShape updateLeaves_shape(DiscreteVoxelShape updatedShape, @Local(argsOnly = true, name = "bounds") BoundingBox bounds) {
		return new BitSetDiscreteVoxelShape4(bounds.getXSpan(), bounds.getYSpan(), bounds.getZSpan(), ((BoundingBox4) bounds).getWSpan());
	}
	@Redirect(method = "lambda$updateLeaves$0", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/DiscreteVoxelShape;fill(III)V"
	))
	private static void updateLeaves_fillShape(
		DiscreteVoxelShape instance, int x, int y, int z,
		@Local(argsOnly = true, name = "posx") BlockPos posx,
		@Local(argsOnly = true, name = "bounds") BoundingBox bounds
	) {
		((DiscreteVoxelShape4) instance).fill(x, y, z, Vec4i.getW(posx) - ((BoundingBox4) bounds).minW());
	}
	@Redirect(method = "updateLeaves", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/DiscreteVoxelShape;isFull(III)Z"
	))
	private static boolean updateLeaves_isFull(
		DiscreteVoxelShape instance, int x, int y, int z,
		@Local(name = "neighborPos") BlockPos.MutableBlockPos neighborPos,
		@Local(argsOnly = true, name = "bounds") BoundingBox bounds,
		@Share("neighborIndexW") LocalIntRef neighborIndexW
	) {
		neighborIndexW.set(Vec4i.getW(neighborPos) - ((BoundingBox4) bounds).minW());
		return ((DiscreteVoxelShape4) instance).isFull(x, y, z, neighborIndexW.get());
	}
	@Redirect(method = "updateLeaves", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/DiscreteVoxelShape;fill(III)V"
	))
	private static void updateLeaves_fill(DiscreteVoxelShape instance, int x, int y, int z, @Share("neighborIndexW") LocalIntRef neighborIndexW) {
		((DiscreteVoxelShape4) instance).fill(x, y, z, neighborIndexW.get());
	}
}
