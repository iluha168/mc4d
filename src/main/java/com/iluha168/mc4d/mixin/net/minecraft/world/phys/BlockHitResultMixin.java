package com.iluha168.mc4d.mixin.net.minecraft.world.phys;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.sugar.Local;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockHitResult.class)
class BlockHitResultMixin extends HitResultMixin {
	@Mixin(targets = "net/minecraft/world/phys/BlockHitResult$1")
	static class StreamCodecMixin {
		@Redirect(method = "decode(Lio/netty/buffer/ByteBuf;)Lnet/minecraft/world/phys/BlockHitResult;", at = @At(
			value = "NEW",
			target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
		))
		Vec3 decode(double x, double y, double z, ByteBuf input, @Local(name = "pos") BlockPos pos) {
			final float clickW = input.readFloat();
			return new Vec4(x, y, z, (double) Vec4i.getW(pos) + clickW);
		}

		@Inject(method = "encode(Lio/netty/buffer/ByteBuf;Lnet/minecraft/world/phys/BlockHitResult;)V", at = @At("TAIL"))
		void encode(
			ByteBuf output, BlockHitResult blockHit, CallbackInfo ci,
			@Local(name = "location") Vec3 location, @Local(name = "blockPos") BlockPos blockPos
		) {
			output.writeFloat((float) (((Vec4) location).w - Vec4i.getW(blockPos)));
		}
	}
}
