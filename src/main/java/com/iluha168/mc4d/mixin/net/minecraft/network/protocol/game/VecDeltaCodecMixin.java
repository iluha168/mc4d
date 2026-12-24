package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.VecDelta4;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.VecDeltaCodec4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import net.minecraft.network.protocol.game.VecDelta;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(VecDeltaCodec.class)
class VecDeltaCodecMixin implements VecDeltaCodec4 {
	@Shadow
	private Vec3 base;

	@Shadow
	static long encode(double input) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	static double decode(long v) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Overwrite
	@Deprecated
	public static boolean isDeltaTooBig(long xa, long ya, long za) {
		throw Err4.arguments3("VecDeltaCodec4#isDeltaTooBig");
	}

	@Overwrite
	@Deprecated
	public Vec3 decode(long xa, long ya, long za) {
		throw Err4.arguments3("VecDeltaCodec4#decode");
	}
	@Override
	public Vec4 decode(long xa, long ya, long za, long wa) {
		if (xa == 0L && ya == 0L && za == 0L && wa == 0L) {
			return (Vec4) this.base;
		}
		final double baseW = ((Vec4) this.base).w;
		final double x = xa == 0L ? this.base.x : decode(encode(this.base.x) + xa);
		final double y = ya == 0L ? this.base.y : decode(encode(this.base.y) + ya);
		final double z = za == 0L ? this.base.z : decode(encode(this.base.z) + za);
		@SuppressWarnings("ConstantValue") final double w = wa == 0L ? baseW : decode(encode(baseW) + wa);
		return new Vec4(x, y, z, w);
	}

	@Redirect(method = "tryEncode(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/network/protocol/game/VecDelta;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/network/protocol/game/VecDeltaCodec;isDeltaTooBig(JJJ)Z"
	))
	boolean tryEncode_isDeltaTooBig(long xa, long ya, long za, @Local(argsOnly = true, name = "pos") Vec3 pos, @Share("wa") LocalLongRef wa) {
		wa.set(this.encodeW((Vec4) pos));
		return VecDeltaCodec4.isDeltaTooBig(xa, ya, za, wa.get());
	}
	@ModifyExpressionValue(method = "tryEncode(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/network/protocol/game/VecDelta;", at = @At(
		value = "NEW",
		target = "(SSS)Lnet/minecraft/network/protocol/game/VecDelta$Linear;"
	))
	VecDelta.Linear tryEncode_linear(VecDelta.Linear delta, @Share("wa") LocalLongRef wa) {
		VecDelta4.Linear.as(delta).setWa((short) wa.get());
		return delta;
	}

	@Override
	public long encodeW(Vec4 pos) {
		return encode(pos.w) - encode(((Vec4) this.base).w);
	}
}
