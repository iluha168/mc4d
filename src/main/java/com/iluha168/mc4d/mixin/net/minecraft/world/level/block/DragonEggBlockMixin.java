package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.util.BlockUtil4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.DragonEggBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DragonEggBlock.class)
public class DragonEggBlockMixin {
	@Redirect(method = "teleport", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"
	))
	BlockPos teleport_offset(BlockPos instance, int x, int y, int z, @Local(name = "random") RandomSource random) {
		return ((BlockPos4) instance).offset(x, y, z, random.nextInt(16) - random.nextInt(16));
	}
	@Redirect(method = "teleport", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/util/BlockUtil;packDifferenceInPosition(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;III)I"
	))
	int teleport_packDifferenceInPosition(BlockPos pos, BlockPos testPos, int xRadius, int yRadius, int zRadius) {
		return BlockUtil4.packDifferenceInPosition(pos, testPos, xRadius, yRadius, zRadius, zRadius);
	}
}
