package com.iluha168.mc4d.mixin.net.minecraft.world.phys.shapes;

import com.iluha168.mc4d.api.net.minecraft.world.phys.shapes.DiscreteVoxelShape4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BitSetDiscreteVoxelShape.class)
public class BitSetDiscreteVoxelShapeMixin {
	@Inject(method = "<init>(III)V", at = @At("TAIL"))
	void banBaseClass(int xSize, int ySize, int zSize, CallbackInfo ci) {
		if (!DiscreteVoxelShape4.__unsafe_3DErrorsDisabled()) {
			throw Err4.arguments3("BitSetDiscreteVoxelShape4::new");
		}
	}
}
