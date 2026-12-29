package com.iluha168.mc4d.mixin.net.minecraft.gametest.framework;

import com.iluha168.mc4d.api.net.minecraft.gametest.framework.GameTestServer4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GameTestServer.class)
class GameTestServerMixin implements GameTestServer4 {
	// TODO the rest

	@ModifyConstant(method = "startTests", constant = @Constant(intValue = -14999992))
	int startTests_negRANGE(int constant) {
		return -GameTestServer4.TEST_POSITION_RANGE;
	}
	@ModifyConstant(method = "startTests", constant = @Constant(intValue = 14999992))
	int startTests_posRANGE(int constant) {
		return GameTestServer4.TEST_POSITION_RANGE;
	}
	@ModifyExpressionValue(method = "startTests", at = @At(
		value = "NEW",
		target = "(III)Lnet/minecraft/core/BlockPos;"
	))
	BlockPos startTests_startPos(BlockPos startPos, @Local(name = "random") RandomSource random) {
		startPos.setW(random.nextIntBetweenInclusive(-GameTestServer4.TEST_POSITION_RANGE, GameTestServer4.TEST_POSITION_RANGE));
		return startPos;
	}

	// TODO the rest
}
