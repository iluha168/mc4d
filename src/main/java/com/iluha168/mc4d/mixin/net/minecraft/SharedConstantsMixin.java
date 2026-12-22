package com.iluha168.mc4d.mixin.net.minecraft;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.SharedConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SharedConstants.class)
class SharedConstantsMixin {
	/** There will be no support for "old" worlds, 3D worlds are fundamentally incompatible, and 4D worlds (this mod) started on 26.1.2 */
	@Definition(id = "debugFlag", method = "Lnet/minecraft/SharedConstants;debugFlag(Ljava/lang/String;)Z")
	@Expression("debugFlag('DISABLE_BLENDING')")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static boolean DEBUG_DISABLE_BLENDING(boolean original) {
		return true;
	}
}
