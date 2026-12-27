package com.iluha168.mc4d.mixin.net.minecraft.gametest.framework;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.StructureGridSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StructureGridSpawner.class)
class StructureGridSpawnerMixin {
	@Redirect(method = "spawnStructure", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;move(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;",
		ordinal = 0
	))
	BlockPos.MutableBlockPos spawnStructure_nextColumn(BlockPos.MutableBlockPos instance, int x, int y, int z) {
		return ((BlockPos4.MutableBlockPos) instance).move(x, y, z, z);
	}
	@Redirect(method = "spawnStructure", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;move(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;",
		ordinal = 1
	))
	BlockPos.MutableBlockPos spawnStructure_nextRow(BlockPos.MutableBlockPos instance, int x, int y, int z) {
		return ((BlockPos4.MutableBlockPos) instance).move(x, y, z, x);
	}
}
