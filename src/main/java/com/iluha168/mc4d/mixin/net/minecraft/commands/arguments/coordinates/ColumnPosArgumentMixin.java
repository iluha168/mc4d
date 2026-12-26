package com.iluha168.mc4d.mixin.net.minecraft.commands.arguments.coordinates;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.server.level.ColumnPos4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ColumnPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(ColumnPosArgument.class)
class ColumnPosArgumentMixin {
	@ModifyExpressionValue(method = "<clinit>", at = @At(
		value = "INVOKE",
		target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;"
	))
	private static List<String> EXAMPLES(List<String> original) {
		return List.of("0 0 0", "~ ~ ~", "~1 ~-2 ~3", "^ ^ ^", "^-1 ^0 ^1");
	}

	@ModifyExpressionValue(method = "getColumnPos", at = @At(
		value = "NEW",
		target = "(II)Lnet/minecraft/server/level/ColumnPos;"
	))
	private static ColumnPos getColumnPos(ColumnPos original, @Local(name = "pos") BlockPos pos) {
		ColumnPos4.as(original).setW(Vec4i.getW(pos));
		return original;
	}
}
