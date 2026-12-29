package com.iluha168.mc4d.mixin.net.minecraft.world.level.lighting;

import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.DataLayer4;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.SkyLightSectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(SkyLightSectionStorage.class)
class SkyLightSectionStorageMixin {
	@ModifyConstant(method = "repeatFirstLayer", constant = @Constant(intValue = DataLayer.SIZE))
	private static int repeatFirstLayer_size(int constant) {
		return DataLayer4.SIZE;
	}
	@ModifyConstant(method = "repeatFirstLayer", constant = @Constant(intValue = DataLayer.SIZE / 128))
	private static int repeatFirstLayer_i(int constant) {
		return DataLayer4.SIZE / 128;
	}
}
