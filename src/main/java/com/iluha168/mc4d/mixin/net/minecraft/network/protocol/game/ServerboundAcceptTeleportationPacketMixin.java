package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerboundAcceptTeleportationPacket.class)
class ServerboundAcceptTeleportationPacketMixin implements ServerboundAcceptTeleportationPacket4 {
	@Unique private double w = Double.NaN;
	@Unique private float wRot = Float.NaN;
	@Unique private float vRot = Float.NaN;

	@Override
	public double w() {
		if (Double.isNaN(this.w)) throw Err4.field4missing("w");
		return this.w;
	}
	@Override
	public void setW(double w) {
		this.w = w;
	}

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

	@Definition(id = "STREAM_CODEC", field = "Lnet/minecraft/network/protocol/game/ServerboundAcceptTeleportationPacket;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;")
	@Expression("STREAM_CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static StreamCodec<FriendlyByteBuf, ServerboundAcceptTeleportationPacket> STREAM_CODEC(StreamCodec<FriendlyByteBuf, ServerboundAcceptTeleportationPacket> original) {
		return StreamCodec.of(
			(output, value) -> {
				original.encode(output, value);
				final ServerboundAcceptTeleportationPacket4 value4 = ServerboundAcceptTeleportationPacket4.as(value);
				output.writeDouble(value4.w());
				output.writeFloat(value4.wRot());
				output.writeFloat(value4.vRot());
			},
			input -> {
				final ServerboundAcceptTeleportationPacket value = original.decode(input);
				final ServerboundAcceptTeleportationPacket4 value4 = ServerboundAcceptTeleportationPacket4.as(value);
				value4.setW(input.readDouble());
				value4.setWRot(input.readFloat());
				value4.setVRot(input.readFloat());
				return value;
			}
		);
	}
}
