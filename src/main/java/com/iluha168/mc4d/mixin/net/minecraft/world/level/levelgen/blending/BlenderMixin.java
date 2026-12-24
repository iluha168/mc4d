package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.blending;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Blender.class)
class BlenderMixin {
	@Inject(method = "of", at = @At("HEAD"), cancellable = true)
	private static void of(@Nullable WorldGenRegion region, CallbackInfoReturnable<Blender> cir) {
		// 4D saves cannot have old chunks
		cir.setReturnValue(Blender.empty());
	}

	// TODO everything else, when a 3D -> 4D world converter is made?
}
