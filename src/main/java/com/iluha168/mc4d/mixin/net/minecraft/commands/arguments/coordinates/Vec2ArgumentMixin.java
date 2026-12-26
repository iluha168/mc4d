package com.iluha168.mc4d.mixin.net.minecraft.commands.arguments.coordinates;

import com.iluha168.mc4d.api.net.minecraft.world.phys.HorizontalVec;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(Vec2Argument.class)
class Vec2ArgumentMixin {
	@ModifyExpressionValue(method = "<clinit>", at = @At(
		value = "INVOKE",
		target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;"
	))
	private static List<String> EXAMPLES(List<String> original) {
		return List.of("0 0 0", "~ ~ ~", "0.1 -0.5 .9", "~1 ~-2 ~3", "^ ^ ^", "^1 ^2 ^3");
	}

	@ModifyExpressionValue(method = "getVec2", at = @At(
		value = "NEW",
		target = "(FF)Lnet/minecraft/world/phys/Vec2;"
	))
	private static Vec2 getVec2(Vec2 original, @Local(name = "vec3") Vec3 vec3) {
		return new HorizontalVec(original.x, original.y, (float) ((Vec4) vec3).w);
	}
}
