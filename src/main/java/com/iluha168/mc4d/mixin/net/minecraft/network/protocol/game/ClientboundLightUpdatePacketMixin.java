package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundLightUpdatePacket4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.BitSet;

@Mixin(ClientboundLightUpdatePacket.class)
class ClientboundLightUpdatePacketMixin implements ClientboundLightUpdatePacket4 {
	@Unique private int w;
	@Unique private boolean wNotSet = true;

	@Override
	public int w() {
		if (this.wNotSet) throw Err4.field4missing("w");
		return this.w;
	}
	@Unique
	private void setW(int w) {
		this.w = w;
		this.wNotSet = false;
	}

	@Definition(id = "STREAM_CODEC", field = "Lnet/minecraft/network/protocol/game/ClientboundLightUpdatePacket;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;")
	@Expression("STREAM_CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static StreamCodec<ByteBuf, ClientboundLightUpdatePacket> STREAM_CODEC(StreamCodec<ByteBuf, ClientboundLightUpdatePacket> original) {
		return StreamCodec.of(
			(output, value) -> {
				original.encode(output, value);
				final ClientboundLightUpdatePacket4 value4 = ClientboundLightUpdatePacket4.as(value);
				ByteBufCodecs.VAR_INT.encode(output, value4.w());
			},
			input -> {
				final ClientboundLightUpdatePacket value = original.decode(input);
				final ClientboundLightUpdatePacketMixin value4 = (ClientboundLightUpdatePacketMixin) (Object) value;
				value4.setW(ByteBufCodecs.VAR_INT.decode(input));
				return value;
			}
		);
	}

	@Inject(method = "<init>(Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/lighting/LevelLightEngine;Ljava/util/BitSet;Ljava/util/BitSet;)V", at = @At("TAIL"))
	void init(ChunkPos pos, LevelLightEngine lightEngine, BitSet skyChangedLightSectionFilter, BitSet blockChangedLightSectionFilter, CallbackInfo ci) {
		this.setW(ChunkPos4.as(pos).w());
	}
}
