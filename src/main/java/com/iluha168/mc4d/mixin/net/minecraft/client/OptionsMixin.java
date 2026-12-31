package com.iluha168.mc4d.mixin.net.minecraft.client;

import com.iluha168.mc4d.api.net.minecraft.server.level.ChunkMap4;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Options.class)
class OptionsMixin {
	@ModifyConstant(
		method = "<init>",
		constant = {
			@Constant(intValue = Options.RENDER_DISTANCE_EXTREME),
			@Constant(intValue = Options.RENDER_DISTANCE_REALLY_FAR),
			@Constant(intValue = Options.RENDER_DISTANCE_FAR)
		},
		slice = @Slice(
			from = @At(
				value = "INVOKE",
				target = "Ljava/lang/Runtime;maxMemory()J"
			),
			to = @At(
				value = "INVOKE",
				target = "Lnet/minecraft/client/Options;load()V"
			)
		)
	)
	private int init_maxAndDefaultDistances(int distance) {
		return ChunkMap4.MAX_VIEW_DISTANCE;
	}
}
