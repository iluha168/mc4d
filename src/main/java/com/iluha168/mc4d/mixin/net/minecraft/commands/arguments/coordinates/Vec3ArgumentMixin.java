package com.iluha168.mc4d.mixin.net.minecraft.commands.arguments.coordinates;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(Vec3Argument.class)
class Vec3ArgumentMixin {
	@ModifyExpressionValue(method = "<clinit>", at = @At(
		value = "INVOKE",
		target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;"
	))
	private static List<String> EXAMPLES(List<String> original) {
		return List.of("0 0 0 0", "~ ~ ~ ~", "^ ^ ^ ^", "^1 ^ ^-5 ^0.5", "0.1 -0.5 .9 -.2", "~0.5 ~1 ~-5 ~-.2");
	}
}
