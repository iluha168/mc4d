package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientboundLevelParticlesPacket.class)
class ClientboundLevelParticlesPacketMixin implements ClientboundLevelParticlesPacket4 {
	@Unique private double w = Double.NaN;
	@Unique private float wDist = Float.NaN;
	@Unique private float wMaxSpeed = Float.NaN;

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
	public float wDist() {
		if (Float.isNaN(this.wDist)) throw Err4.field4missing("wDist");
		return this.wDist;
	}
	@Override
	public void setWDist(float wDist) {
		this.wDist = wDist;
	}

	@Override
	public float wMaxSpeed() {
		if (Float.isNaN(this.wMaxSpeed)) throw Err4.field4missing("wMaxSpeed");
		return this.wMaxSpeed;
	}
	@Override
	public void setWMaxSpeed(float wMaxSpeed) {
		this.wMaxSpeed = wMaxSpeed;
	}

	@Definition(id = "STREAM_CODEC", field = "Lnet/minecraft/network/protocol/game/ClientboundLevelParticlesPacket;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;")
	@Expression("STREAM_CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelParticlesPacket> STREAM_CODEC(StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelParticlesPacket> original) {
		return StreamCodec.of(
			(output, value) -> {
				original.encode(output, value);
				final ClientboundLevelParticlesPacket4 value4 = ClientboundLevelParticlesPacket4.as(value);
				output.writeDouble(value4.w());
				output.writeFloat(value4.wDist());
				output.writeFloat(value4.wMaxSpeed());
			},
			input -> {
				final ClientboundLevelParticlesPacket value = original.decode(input);
				final ClientboundLevelParticlesPacket4 value4 = ClientboundLevelParticlesPacket4.as(value);
				value4.setW(input.readDouble());
				value4.setWDist(input.readFloat());
				value4.setWMaxSpeed(input.readFloat());
				return value;
			}
		);
	}
}
