package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.entity.InterpolationHandler4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(InterpolationHandler.class)
interface InterpolationHandlerMixin extends InterpolationHandler4 {
	@Mixin(InterpolationHandler.NoOpInterpolationHandler.class)
	class NoOpInterpolationHandlerMixin implements InterpolationHandler4 {
		@Overwrite
		@Deprecated
		public boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, boolean hasRotation) {
			throw Err4.rotation("InterpolationHandler4#interpolateTo");
		}
		@Override
		public boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, float wRot, float vRot, boolean hasRotation) {
			return false;
		}
	}
}
