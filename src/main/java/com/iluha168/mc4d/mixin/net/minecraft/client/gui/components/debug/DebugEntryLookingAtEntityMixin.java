package com.iluha168.mc4d.mixin.net.minecraft.client.gui.components.debug;

import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAtEntity;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugEntryLookingAtEntity.class)
class DebugEntryLookingAtEntityMixin {
	@Inject(method = "lambda$display$0", at = @At("TAIL"))
	private static void display(Entity entity, DebugFact fact, CallbackInfo ci) {
		fact.text(", ").formattedValue("%.2f", ((Entity4) entity).getW());
	}
}
