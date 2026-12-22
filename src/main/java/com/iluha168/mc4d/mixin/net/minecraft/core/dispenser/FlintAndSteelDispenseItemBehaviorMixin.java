package com.iluha168.mc4d.mixin.net.minecraft.core.dispenser;

import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.FlintAndSteelDispenseItemBehavior;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FlintAndSteelDispenseItemBehavior.class)
class FlintAndSteelDispenseItemBehaviorMixin {
	@Redirect(method = "tryIgniteExplosiveEntities", at = @At(
		value = "NEW",
		target = "(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB tryIgniteExplosiveEntities(BlockPos pos) {
		return new AABB4(pos);
	}
}
