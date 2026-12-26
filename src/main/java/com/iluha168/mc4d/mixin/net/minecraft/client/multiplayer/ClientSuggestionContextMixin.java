package com.iluha168.mc4d.mixin.net.minecraft.client.multiplayer;

import com.iluha168.mc4d.api.net.minecraft.commands.suggestions.SuggestionContext4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientSuggestionContext.class)
class ClientSuggestionContextMixin {
	@Shadow
	private static String prettyPrint(double value) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private static String prettyPrint(int value) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@ModifyExpressionValue(method = "relevantCoordinates", at = @At(
		value = "NEW",
		target = "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/commands/suggestions/SuggestionContext$TextCoordinates;"
	))
	SuggestionContext.TextCoordinates relevantCoordinates(
		SuggestionContext.TextCoordinates original,
		@Local(name = "pos") BlockPos pos
	) {
		SuggestionContext4.TextCoordinates.as(original).setW(prettyPrint(Vec4i.getW(pos)));
		return original;
	}

	@ModifyExpressionValue(method = "absoluteCoordinates", at = @At(
		value = "NEW",
		target = "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/commands/suggestions/SuggestionContext$TextCoordinates;"
	))
	SuggestionContext.TextCoordinates absoluteCoordinates(
		SuggestionContext.TextCoordinates original,
		@Local(name = "pos") Vec3 pos
	) {
		SuggestionContext4.TextCoordinates.as(original).setW(prettyPrint(((Vec4) pos).w));
		return original;
	}
}
