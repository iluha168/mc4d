package com.iluha168.mc4d.mixin.net.minecraft.core;

import com.iluha168.mc4d.api.net.minecraft.core.CompositeDirection4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.CompositeDirection;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Set;

@Mixin(CompositeDirection.class)
abstract class CompositeDirectionMixin implements CompositeDirection4 {
	@Shadow
	@Final
	private Vec3i step;

	@Redirect(method = "<init>([Lnet/minecraft/core/Direction;)V", at = @At(
		value = "NEW",
		target = "(III)Lnet/minecraft/core/Vec3i;"
	))
	private static Vec3i init(int x, int y, int z, @Local(name = "immutableDirections") Set<Direction> immutableDirections) {
		int w = 0;
		for (final Direction direction : immutableDirections)
			w += direction.getStepW();
		return Vec4i.from(x, y, z, w);
	}

	@ModifyExpressionValue(method = "compose", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/Vec3i;setZ(I)Lnet/minecraft/core/Vec3i;"
	))
	Vec3i compose(Vec3i step, @Local(argsOnly = true, name = "other") CompositeDirection other) {
		return step.setW(step.getW() + other.getStepW());
	}

	@Override
	public int getStepW() {
		return this.step.getW();
	}

	// TODO Direction8
}
