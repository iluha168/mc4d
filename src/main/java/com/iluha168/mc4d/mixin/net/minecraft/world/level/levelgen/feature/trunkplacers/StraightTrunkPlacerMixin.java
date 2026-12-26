package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(StraightTrunkPlacer.class)
class StraightTrunkPlacerMixin {
	@ModifyVariable(method = "placeTrunk", name = "northWestCorner", at = @At("STORE"))
	private BlockPos placeTrunk_kataCorner(BlockPos northWestCorner, @Local(name = "distToNorthWestCorner") int distToNorthWestCorner) {
		return ((BlockPos4) northWestCorner).kata(distToNorthWestCorner);
	}
	@ModifyVariable(method = "placeTrunk", name = "southEastCorner", at = @At("STORE"))
	private BlockPos placeTrunk_anaCorner(BlockPos southEastCorner, @Local(name = "distToSouthEastCorner") int distToSouthEastCorner) {
		return ((BlockPos4) southEastCorner).ana(distToSouthEastCorner);
	}
}
