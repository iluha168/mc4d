package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.MushroomBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(MushroomBlock.class)
class MushroomBlockMixin {
	@Redirect(method = "randomTick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"
	))
	private BlockPos randomTick(BlockPos pos, int x, int y, int z, @Local(argsOnly = true, name = "random") RandomSource random) {
		return ((BlockPos4) pos).offset(x, y, z, random.nextInt(3) - 1);
	}

	@Redirect(method = "canSpread", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"
	))
	private static BlockPos canSpread_offset(BlockPos pos, int x, int y, int z) {
		return ((BlockPos4) pos).offset(x, y, z, z);
	}
	@ModifyArg(method = "canSpread", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/blockscan/BlockMatcher;atMostMatched(I)Z"
	))
	private static int canSpread_max(int max) {
		return (max + 1) * 9 - 1; // Preserve vanilla's density (9x3x9 -> 9x3x9x9).
	}
}
