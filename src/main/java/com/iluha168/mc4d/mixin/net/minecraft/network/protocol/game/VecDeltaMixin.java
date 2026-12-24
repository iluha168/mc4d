package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.VecDelta4;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.VecDeltaCodec4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.VecDelta;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(VecDelta.class)
interface VecDeltaMixin extends VecDelta4 {
	@ModifyExpressionValue(method = "<clinit>", at = @At(
		value = "NEW",
		target = "(SSS)Lnet/minecraft/network/protocol/game/VecDelta$Linear;"
	))
	private static VecDelta.Linear ZERO(VecDelta.Linear zero) {
		VecDelta4.Linear.as(zero).setWa((short) 0);
		return zero;
	}

	@ModifyExpressionValue(method = "read", at = @At(
		value = "NEW",
		target = "(SSS)Lnet/minecraft/network/protocol/game/VecDelta$Linear;"
	))
	private static VecDelta.Linear read_linear(VecDelta.Linear delta, @Local(argsOnly = true, name = "input") FriendlyByteBuf input) {
		VecDelta4.Linear.as(delta).setWa(input.readShort());
		return delta;
	}
	@ModifyConstant(method = "read", constant = @Constant(intValue = 7))
	private static int read_minBytesPerStep(int constant) {
		return VecDelta4.Stepped.MIN_BYTES_PER_STEP;
	}
	@ModifyExpressionValue(method = "read", at = @At(
		value = "NEW",
		target = "(SSSI)Lnet/minecraft/network/protocol/game/VecDelta$Stepped$DeltaStep;"
	))
	private static VecDelta.Stepped.DeltaStep read_step(VecDelta.Stepped.DeltaStep step, @Local(argsOnly = true, name = "input") FriendlyByteBuf input) {
		VecDelta4.Stepped.DeltaStep.as(step).setWa(input.readShort());
		return step;
	}

	@Definition(id = "writeShort", method = "Lnet/minecraft/network/FriendlyByteBuf;writeShort(I)Lnet/minecraft/network/FriendlyByteBuf;")
	@Definition(id = "za", local = @Local(type = short.class, name = "za"))
	@Expression("?.writeShort(za)")
	@Inject(method = "write", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
	private static void write_linear(FriendlyByteBuf output, VecDelta delta, CallbackInfo ci) {
		output.writeShort(VecDelta4.Linear.as((VecDelta.Linear) delta).wa());
	}
	@Definition(id = "writeShort", method = "Lnet/minecraft/network/FriendlyByteBuf;writeShort(I)Lnet/minecraft/network/FriendlyByteBuf;")
	@Definition(id = "za", field = "Lnet/minecraft/network/protocol/game/VecDelta$Stepped$DeltaStep;za:S")
	@Expression("?.writeShort(?.za)")
	@Inject(method = "write", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
	private static void write_step(FriendlyByteBuf output, VecDelta delta, CallbackInfo ci, @Local(name = "step") VecDelta.Stepped.DeltaStep step) {
		output.writeShort(VecDelta4.Stepped.DeltaStep.as(step).wa());
	}

	@Mixin(VecDelta.Linear.class)
	class LinearMixin implements VecDelta4.Linear {
		@Unique private short wa;
		@Unique private boolean waNotSet = true;

		@Override
		public short wa() {
			if (this.waNotSet) throw Err4.field4missing("wa");
			return this.wa;
		}
		@Override
		public void setWa(short wa) {
			this.wa = wa;
			this.waNotSet = false;
		}

		@Override
		public boolean hasDeltaW() {
			return this.wa() != 0;
		}

		@Redirect(method = "decode", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/VecDeltaCodec;decode(JJJ)Lnet/minecraft/world/phys/Vec3;"
		))
		Vec3 decode(VecDeltaCodec positionCodec, long xa, long ya, long za) {
			return ((VecDeltaCodec4) positionCodec).decode(xa, ya, za, this.wa());
		}
	}

	@Mixin(VecDelta.Stepped.class)
	class SteppedMixin implements VecDelta4.Stepped {
		@Shadow
		@Final
		private List<VecDelta.Stepped.DeltaStep> steps;

		@Override
		public boolean hasDeltaW() {
			for (final VecDelta.Stepped.DeltaStep step : this.steps) {
				if (VecDelta4.Stepped.DeltaStep.as(step).wa() != 0) {
					return true;
				}
			}

			return false;
		}

		@Redirect(method = "decode", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/VecDeltaCodec;decode(JJJ)Lnet/minecraft/world/phys/Vec3;"
		))
		Vec3 decode(VecDeltaCodec positionCodec, long xa, long ya, long za, @Local(name = "e") VecDelta.Stepped.DeltaStep e) {
			return ((VecDeltaCodec4) positionCodec).decode(xa, ya, za, VecDelta4.Stepped.DeltaStep.as(e).wa());
		}

		@Redirect(method = "tryEncode", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/VecDeltaCodec;isDeltaTooBig(JJJ)Z"
		))
		private static boolean tryEncode_isDeltaTooBig(
			long xa, long ya, long za,
			@Local(argsOnly = true, name = "positionCodec") VecDeltaCodec positionCodec,
			@Local(name = "pos") Vec3 pos,
			@Share("wa") LocalLongRef wa
		) {
			wa.set(((VecDeltaCodec4) positionCodec).encodeW((Vec4) pos));
			return VecDeltaCodec4.isDeltaTooBig(xa, ya, za, wa.get());
		}
		@ModifyExpressionValue(method = "tryEncode", at = @At(
			value = "NEW",
			target = "(SSSI)Lnet/minecraft/network/protocol/game/VecDelta$Stepped$DeltaStep;"
		))
		private static VecDelta.Stepped.DeltaStep tryEncode_step(VecDelta.Stepped.DeltaStep step, @Share("wa") LocalLongRef wa) {
			VecDelta4.Stepped.DeltaStep.as(step).setWa((short) wa.get());
			return step;
		}

		@Mixin(VecDelta.Stepped.DeltaStep.class)
		static class DeltaStepMixin implements VecDelta4.Stepped.DeltaStep {
			@Unique private short wa;
			@Unique private boolean waNotSet = true;

			@Override
			public short wa() {
				if (this.waNotSet) throw Err4.field4missing("wa");
				return this.wa;
			}
			@Override
			public void setWa(short wa) {
				this.wa = wa;
				this.waNotSet = false;
			}
		}
	}
}
