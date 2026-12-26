package com.iluha168.mc4d.mixin.net.minecraft.client.gui.components.debug;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAt;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugEntryLookingAt.DebugEntryLookingAtState.class)
class DebugEntryLookingAtMixin {
	@Inject(method = "lambda$extractInfo$0", at = @At("TAIL"))
	private static void extractInfo(BlockPos pos, DebugFact fact, CallbackInfo ci) {
		fact.text(", ").value(Vec4i.getW(pos));
	}
}
