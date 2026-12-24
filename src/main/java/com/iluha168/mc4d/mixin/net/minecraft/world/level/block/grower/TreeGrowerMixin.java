package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.grower;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.block.grower.TreeGrower4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(TreeGrower.class)
class TreeGrowerMixin implements TreeGrower4 {
	@SuppressWarnings({"OptionalUsedAsFieldOrParameterType", "OptionalGetWithoutIsPresent"})
	@Redirect(method = "growTree", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"
	))
	private BlockPos growTree(
		BlockPos pos, int x, int y, int z,
	    @Local(name = "twoByTwoSaplingPos") Optional<TreeGrower.TwoByTwoSaplingPos> twoByTwoSaplingPos
	) {
		final int dw = TreeGrower4.TwoByTwoSaplingPos.as(twoByTwoSaplingPos.get()).offsetW();
		return ((BlockPos4) pos).offset(x, y, z, dw);
	}

	@Overwrite
	@Deprecated
	private static List<Pair<BlockState, BlockPos>> getSurroundingBlockStates(ServerLevel level, BlockPos pos, int dx, int dz) {
		throw Err4.arguments2("TreeGrower4#getSurroundingBlockStates");
	}

	@Redirect(method = "hasFlowers", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"
	))
	private BlockPos hasFlowers(BlockPos pos, int x, int y, int z) {
		return ((BlockPos4) pos).offset(x, y, z, z);
	}

	@Definition(id = "dz", local = @Local(type = int.class, name = "dz"))
	@Expression("dz = @(0)")
	@Inject(method = "findTwoByTwoSaplingPos", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static void findTwoByTwoSaplingPos_w(
		ServerLevel level, BlockState state, BlockPos pos,
		CallbackInfoReturnable<Optional<?>> cir, @Share("dw") LocalIntRef dw
	) {
		dw.set(0);
	}
	@Definition(id = "dz", local = @Local(type = int.class, name = "dz"))
	@Expression("dz = dz + @(-1)")
	@ModifyExpressionValue(method = "findTwoByTwoSaplingPos", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static int findTwoByTwoSaplingPos_decrementW(int minusOne, @Share("dw") LocalIntRef dw) {
		final int dwDec = dw.get() - 1;
		if (dwDec >= -1) {
			dw.set(dwDec);
			return 0;
		}
		dw.set(0);
		return minusOne;
	}
	@Redirect(method = "findTwoByTwoSaplingPos", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/grower/TreeGrower;getSurroundingBlockStates(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;II)Ljava/util/List;"
	))
	private static List<Pair<BlockState, BlockPos>> findTwoByTwoSaplingPos_getSurroundingBlockStates(
		ServerLevel level, BlockPos pos, int dx, int dz, @Share("dw") LocalIntRef dw
	) {
		return TreeGrower4.getSurroundingBlockStates(level, pos, dx, dz, dw.get());
	}
	@ModifyExpressionValue(method = "findTwoByTwoSaplingPos", at = @At(
		value = "NEW",
		target = "(IILjava/util/List;)Lnet/minecraft/world/level/block/grower/TreeGrower$TwoByTwoSaplingPos;"
	))
	private static TreeGrower.TwoByTwoSaplingPos findTwoByTwoSaplingPos_offsetW(TreeGrower.TwoByTwoSaplingPos original, @Share("dw") LocalIntRef dw) {
		TreeGrower4.TwoByTwoSaplingPos.as(original).setOffsetW(dw.get());
		return original;
	}

	@Mixin(targets = "net.minecraft.world.level.block.grower.TreeGrower$TwoByTwoSaplingPos")
	static class TwoByTwoSaplingPosMixin implements TreeGrower4.TwoByTwoSaplingPos {
		@Unique
		private int offsetW;

		@Override
		public int offsetW() {
			return this.offsetW;
		}
		@Override
		public void setOffsetW(int offsetW) {
			this.offsetW = offsetW;
		}
	}
}
