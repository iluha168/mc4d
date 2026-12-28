package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.util.BlockUtil4;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.DragonEggBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DragonEggBlock.class)
public class DragonEggBlockMixin {
	@Redirect(method = "teleport", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/util/BlockUtil;packDifferenceInPosition(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;III)I"
	))
	int teleport_packDifferenceInPosition(BlockPos pos, BlockPos testPos, int xRadius, int yRadius, int zRadius) {
		return BlockUtil4.packDifferenceInPosition(pos, testPos, xRadius, yRadius, zRadius, zRadius);
	}
}
