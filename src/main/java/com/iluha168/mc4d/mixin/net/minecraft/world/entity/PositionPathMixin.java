package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.PositionPath;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PositionPath.class)
interface PositionPathMixin {
	@Mixin(PositionPath.Linear.class)
	class LinearMixin {
		@Redirect(method = "<clinit>", at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/world/phys/Vec3;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;",
			opcode = Opcodes.GETSTATIC
		))
		private static StreamCodec<ByteBuf, Vec4> STREAM_CODEC() {
			return Vec4.STREAM_CODEC;
		}
	}
}
