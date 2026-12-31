package com.iluha168.mc4d.mixin.net.minecraft.world.phys;

import com.iluha168.mc4d.api.net.minecraft.world.phys.RotationVec;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Vec3.class)
class Vec3Mixin {
	@Definition(id = "CODEC", field = "Lnet/minecraft/world/phys/Vec3;CODEC:Lcom/mojang/serialization/Codec;")
	@Expression("CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static Codec<Vec3> CODEC(Codec<Vec3> original) {
		return Codec.DOUBLE
			.listOf()
			.comapFlatMap(
				input -> Util
					.fixedSize(input, 4)
					.map(doubles -> new Vec4(doubles.getFirst(), doubles.get(1), doubles.get(2), doubles.get(3))),
				pos -> List.of(pos.x, pos.y, pos.z, ((Vec4) pos).w)
			);
	}

	/** {@link Vec3#STREAM_CODEC} */
	@Mixin(targets = "net.minecraft.world.phys.Vec3$1")
	static class StreamCodecMixin {
		@Redirect(method = "decode(Lio/netty/buffer/ByteBuf;)Lnet/minecraft/world/phys/Vec3;", at = @At(
			value = "NEW",
			target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
		))
		Vec3 decode(double x, double y, double z, @Local(argsOnly = true, name = "input") ByteBuf input) {
			return new Vec4(x, y, z, input.readDouble());
		}

		@Inject(method = "encode(Lio/netty/buffer/ByteBuf;Lnet/minecraft/world/phys/Vec3;)V", at = @At("TAIL"))
		void encode(ByteBuf output, Vec3 value, CallbackInfo ci) {
			output.writeDouble(((Vec4) value).w);
		}
	}

	@Definition(id = "Vec3", type = Vec3.class)
	@Expression("@(new Vec3(?, ?, ?))")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static Vec3 ZERO__XYZ_AXIS(Vec3 original) {
		return new Vec4(original.x, original.y, original.z, 0.0);
	}

	@Overwrite
	@Deprecated
	public static Vec3 atLowerCornerWithOffset(Vec3i pos, double x, double y, double z) {
		throw Err4.arguments3("Vec4#atLowerCornerWithOffset");
	}

	@Inject(method = "<init>(Lnet/minecraft/core/Vec3i;)V", at = @At("HEAD"))
	private static void init_Vec3i(Vec3i vec, CallbackInfo ci) {
		throw Err4.return3("Vec4#<init>");
	}

	@Redirect(method = "directionFromRotation(Lnet/minecraft/world/phys/Vec2;)Lnet/minecraft/world/phys/Vec3;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/Vec3;directionFromRotation(FF)Lnet/minecraft/world/phys/Vec3;"
	))
	private static Vec3 directionFromRotation_fromVec(float rotX, float rotY, @Local(argsOnly = true, name = "rotation") Vec2 rotation) {
		return Vec4.directionFromRotation(rotX, rotY, ((RotationVec) rotation).w);
	}

	@Overwrite
	@Deprecated
	public static Vec3 directionFromRotation(float rotX, float rotY) {
		throw Err4.rotation("Vec4#directionFromRotation");
	}
}
