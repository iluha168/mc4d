package com.iluha168.mc4d.mixin.net.minecraft.client;

import com.iluha168.mc4d.api.net.minecraft.server.level.ChunkMap4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.GraphicsPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GraphicsPreset.class)
class GraphicsPresetMixin {
	@Definition(id = "set", method = "Lnet/minecraft/client/GraphicsPreset;set(Lnet/minecraft/client/gui/screens/options/OptionsSubScreen;Lnet/minecraft/client/OptionInstance;Ljava/lang/Object;)V")
	@Definition(id = "renderDistance", method = "Lnet/minecraft/client/Options;renderDistance()Lnet/minecraft/client/OptionInstance;")
	@Expression("set(?, ?.renderDistance(), @(?))")
	@ModifyExpressionValue(method = "apply", at = @At("MIXINEXTRAS:EXPRESSION"))
	int apply_maxRenderDistance(int renderDistance) {
		return Math.min(renderDistance, ChunkMap4.MAX_VIEW_DISTANCE);
	}
	@Definition(id = "set", method = "Lnet/minecraft/client/GraphicsPreset;set(Lnet/minecraft/client/gui/screens/options/OptionsSubScreen;Lnet/minecraft/client/OptionInstance;Ljava/lang/Object;)V")
	@Definition(id = "simulationDistance", method = "Lnet/minecraft/client/Options;simulationDistance()Lnet/minecraft/client/OptionInstance;")
	@Expression("set(?, ?.simulationDistance(), @(?))")
	@ModifyExpressionValue(method = "apply", at = @At("MIXINEXTRAS:EXPRESSION"))
	int apply_maxSimulationDistance(int simulationDistance) {
		return Math.min(simulationDistance, ChunkMap4.MAX_VIEW_DISTANCE);
	}
}
