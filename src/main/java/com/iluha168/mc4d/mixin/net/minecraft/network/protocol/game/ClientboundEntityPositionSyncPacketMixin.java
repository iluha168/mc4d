package com.iluha168.mc4d.mixin.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientboundEntityPositionSyncPacket.class)
class ClientboundEntityPositionSyncPacketMixin implements ClientboundEntityPositionSyncPacket4 {
	@Unique private float wRot = Float.NaN;
	@Unique private float vRot = Float.NaN;
	@Unique private float wHeadRot = Float.NaN;

	@Override
	public float wRot() {
		if (Float.isNaN(this.wRot)) throw Err4.field4missing("wRot");
		return this.wRot;
	}

	@Override
	public float vRot() {
		if (Float.isNaN(this.vRot)) throw Err4.field4missing("vRot");
		return this.vRot;
	}

	@Override
	public float wHeadRot() {
		if (Float.isNaN(this.wHeadRot)) throw Err4.field4missing("wHeadRot");
		return this.wHeadRot;
	}

	@Definition(id = "STREAM_CODEC", field = "Lnet/minecraft/network/protocol/game/ClientboundEntityPositionSyncPacket;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;")
	@Expression("STREAM_CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static StreamCodec<FriendlyByteBuf, ClientboundEntityPositionSyncPacket> STREAM_CODEC(StreamCodec<FriendlyByteBuf, ClientboundEntityPositionSyncPacket> original) {
		return StreamCodec.of(
			(output, value) -> {
				original.encode(output, value);
				final ClientboundEntityPositionSyncPacket4 value4 = ClientboundEntityPositionSyncPacket4.as(value);
				output.writeFloat(value4.wRot());
				output.writeFloat(value4.vRot());
				output.writeFloat(value4.wHeadRot());
			},
			input -> {
				final ClientboundEntityPositionSyncPacket value = original.decode(input);
				final ClientboundEntityPositionSyncPacketMixin value4 = (ClientboundEntityPositionSyncPacketMixin) (Object) value;
				value4.wRot = input.readFloat();
				value4.vRot = input.readFloat();
				value4.wHeadRot = input.readFloat();
				return value;
			}
		);
	}

	@ModifyExpressionValue(method = "of(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/PositionPath;)Lnet/minecraft/network/protocol/game/ClientboundEntityPositionSyncPacket;", at = @At(
		value = "NEW",
		target = "(ILnet/minecraft/world/entity/PositionPath;FFFZ)Lnet/minecraft/network/protocol/game/ClientboundEntityPositionSyncPacket;"
	))
	private static ClientboundEntityPositionSyncPacket of(ClientboundEntityPositionSyncPacket packet, @Local(argsOnly = true, name = "entity") Entity entity) {
		final ClientboundEntityPositionSyncPacketMixin packet4 = (ClientboundEntityPositionSyncPacketMixin) (Object) packet;
		final Entity4 entity4 = (Entity4) entity;
		//noinspection DataFlowIssue
		packet4.wRot = entity4.getWRot();
		packet4.vRot = entity4.getVRot();
		packet4.wHeadRot = entity4.getWHeadRot();
		return packet;
	}
}
