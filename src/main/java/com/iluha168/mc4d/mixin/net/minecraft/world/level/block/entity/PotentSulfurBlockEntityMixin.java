package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.entity;

import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import net.minecraft.world.level.block.entity.PotentSulfurBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PotentSulfurBlockEntity.class)
class PotentSulfurBlockEntityMixin extends BlockEntityMixin {
	@Redirect(method = "lambda$static$5", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;expandTowards(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB LAUNCH_ENTITY_TICKER_expandTowards(AABB instance, double xa, double ya, double za) {
		return ((AABB4) instance).expandTowards(xa, ya, za, za);
	}
	@Redirect(method = "lambda$static$5", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	private static Vec3 LAUNCH_ENTITY_TICKER_addDeltaMovement(double x, double y, double z) {
		return new Vec4(x, y, z, z);
	}
}
