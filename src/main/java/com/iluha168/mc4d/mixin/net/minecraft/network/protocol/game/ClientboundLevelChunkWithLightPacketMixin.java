package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.BitSet;

@Mixin(ClientboundLevelChunkWithLightPacket.class)
class ClientboundLevelChunkWithLightPacketMixin implements ClientboundLevelChunkWithLightPacket4 {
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

	@Definition(id = "STREAM_CODEC", field = "Lnet/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;")
	@Expression("STREAM_CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelChunkWithLightPacket> STREAM_CODEC(StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelChunkWithLightPacket> original) {
		return StreamCodec.of(
			(output, value) -> {
				original.encode(output, value);
				final ClientboundLevelChunkWithLightPacket4 value4 = ClientboundLevelChunkWithLightPacket4.as(value);
				output.writeInt(value4.w());
			},
			input -> {
				final ClientboundLevelChunkWithLightPacket value = original.decode(input);
				final ClientboundLevelChunkWithLightPacketMixin value4 = (ClientboundLevelChunkWithLightPacketMixin) (Object) value;
				value4.setW(input.readInt());
				return value;
			}
		);
	}

	@Inject(method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/lighting/LevelLightEngine;Ljava/util/BitSet;Ljava/util/BitSet;)V", at = @At("TAIL"))
	void init(
		LevelChunk levelChunk, LevelLightEngine lightEngine, BitSet skyChangedLightSectionFilter, BitSet blockChangedLightSectionFilter, CallbackInfo ci,
		@Local(name = "chunkPos") ChunkPos chunkPos
	) {
		this.setW(ChunkPos4.as(chunkPos).w());
	}
}
