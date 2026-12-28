package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import net.minecraft.world.level.block.MushroomBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MushroomBlock.class)
class MushroomBlockMixin {
	@ModifyArg(method = "canSpread", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/blockscan/BlockMatcher;atMostMatched(I)Z"
	))
	private static int canSpread_max(int max) {
		return (max + 1) * 9 - 1; // Preserve vanilla's density (9x3x9 -> 9x3x9x9).
	}
}
