package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.google.common.collect.ImmutableList;
import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LiquidBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LiquidBlock.class)
class LiquidBlockMixin {
	@ModifyExpressionValue(method = "<clinit>", at = @At(
		value = "INVOKE",
		target = "Lcom/google/common/collect/ImmutableList;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableList;"
	))
	private static ImmutableList<Direction> POSSIBLE_FLOW_DIRECTIONS(ImmutableList<Direction> original) {
		return ImmutableList.<Direction>builder().addAll(original).add(Direction4.ANA, Direction4.KATA).build();
	}
}
