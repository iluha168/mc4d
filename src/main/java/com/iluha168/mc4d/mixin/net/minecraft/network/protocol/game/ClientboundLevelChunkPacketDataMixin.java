package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(ClientboundLevelChunkPacketData.class)
class ClientboundLevelChunkPacketDataMixin implements ClientboundLevelChunkPacketData4 {
	@Shadow
	@Final
	private List<ClientboundLevelChunkPacketData.BlockEntityInfo> blockEntitiesData;

	@Overwrite
	@Deprecated
	public void forEachBlockEntityTag(int chunkX, int chunkZ, ClientboundLevelChunkPacketData.BlockEntityTagOutput output) {
		throw Err4.arguments2("ClientboundLevelChunkPacketData4#forEachBlockEntityTag");
	}
	@Override
	public void forEachBlockEntityTag(int chunkX, int chunkZ, int chunkW, ClientboundLevelChunkPacketData.BlockEntityTagOutput output) {
		final int baseX = 16 * chunkX;
		final int baseZ = 16 * chunkZ;
		final int baseW = 16 * chunkW;
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		final BlockPos4.MutableBlockPos pos4 = (BlockPos4.MutableBlockPos) pos;

		for (final ClientboundLevelChunkPacketData.BlockEntityInfo data : this.blockEntitiesData) {
			final int unpackedX = baseX + SectionPos.sectionRelative(data.packedXZ() >> 4);
			final int unpackedZ = baseZ + SectionPos.sectionRelative(data.packedXZ());
			final int unpackedW = baseW + SectionPos.sectionRelative(ClientboundLevelChunkPacketData4.BlockEntityInfo.as(data).packedW());
			pos4.set(unpackedX, data.y(), unpackedZ, unpackedW);
			output.accept(pos, data.type(), data.tag().orElse(null));
		}
	}

	@Mixin(ClientboundLevelChunkPacketData.BlockEntityInfo.class)
	static class BlockEntityInfoMixin implements ClientboundLevelChunkPacketData4.BlockEntityInfo {
		@Unique private byte packedW;
		@Unique private boolean packedWNotSet = true;

		@Override
		public byte packedW() {
			if (this.packedWNotSet) throw Err4.field4missing("packedW");
			return this.packedW;
		}
		@Unique
		private void setPackedW(byte packedW) {
			this.packedW = packedW;
			this.packedWNotSet = false;
		}

		@Definition(id = "STREAM_CODEC", field = "Lnet/minecraft/network/protocol/game/ClientboundLevelChunkPacketData$BlockEntityInfo;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;")
		@Expression("STREAM_CODEC = @(?)")
		@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
		private static StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelChunkPacketData.BlockEntityInfo> STREAM_CODEC(StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelChunkPacketData.BlockEntityInfo> original) {
			return StreamCodec.of(
				(output, value) -> {
					original.encode(output, value);
					final ClientboundLevelChunkPacketData4.BlockEntityInfo value4 = ClientboundLevelChunkPacketData4.BlockEntityInfo.as(value);
					output.writeByte(value4.packedW());
				},
				input -> {
					final ClientboundLevelChunkPacketData.BlockEntityInfo value = original.decode(input);
					final BlockEntityInfoMixin value4 = (BlockEntityInfoMixin) (Object) value;
					value4.setPackedW(input.readByte());
					return value;
				}
			);
		}

		@ModifyExpressionValue(method = "create", at = @At(
			value = "NEW",
			target = "(BSLnet/minecraft/world/level/block/entity/BlockEntityType;Ljava/util/Optional;)Lnet/minecraft/network/protocol/game/ClientboundLevelChunkPacketData$BlockEntityInfo;"
		))
		private static ClientboundLevelChunkPacketData.BlockEntityInfo create(ClientboundLevelChunkPacketData.BlockEntityInfo info, @Local(name = "pos") BlockPos pos) {
			final byte w = (byte) SectionPos.sectionRelative(Vec4i.getW(pos));
			((BlockEntityInfoMixin) (Object) info).setPackedW(w);
			return info;
		}
	}
}
