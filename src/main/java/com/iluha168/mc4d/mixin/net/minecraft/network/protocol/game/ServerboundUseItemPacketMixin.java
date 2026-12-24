package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ServerboundUseItemPacket4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerboundUseItemPacket.class)
class ServerboundUseItemPacketMixin implements ServerboundUseItemPacket4 {
	@Unique private float wRot = Float.NaN;
	@Unique private float vRot = Float.NaN;

	@Override
	public float wRot() {
		if (Float.isNaN(this.wRot)) throw Err4.field4missing("wRot");
		return this.wRot;
	}
	@Override
	public void setWRot(float wRot) {
		this.wRot = wRot;
	}

	@Override
	public float vRot() {
		if (Float.isNaN(this.vRot)) throw Err4.field4missing("vRot");
		return this.vRot;
	}
	@Override
	public void setVRot(float vRot) {
		this.vRot = vRot;
	}

	@Definition(id = "STREAM_CODEC", field = "Lnet/minecraft/network/protocol/game/ServerboundUseItemPacket;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;")
	@Expression("STREAM_CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static StreamCodec<FriendlyByteBuf, ServerboundUseItemPacket> STREAM_CODEC(StreamCodec<FriendlyByteBuf, ServerboundUseItemPacket> original) {
		return StreamCodec.of(
			(output, value) -> {
				original.encode(output, value);
				final ServerboundUseItemPacket4 value4 = ServerboundUseItemPacket4.as(value);
				output.writeFloat(value4.wRot());
				output.writeFloat(value4.vRot());
			},
			input -> {
				final ServerboundUseItemPacket value = original.decode(input);
				final ServerboundUseItemPacket4 value4 = ServerboundUseItemPacket4.as(value);
				value4.setWRot(input.readFloat());
				value4.setVRot(input.readFloat());
				return value;
			}
		);
	}
}
