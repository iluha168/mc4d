package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Leashable.class)
interface LeashableMixin {
	// TODO AXIS_SPECIFIC_ELASTICITY
	// TODO ENTITY_ATTACHMENT_POINT
	// TODO LEASHER_ATTACHMENT_POINT
	// TODO SHARED_QUAD_ATTACHMENT_POINTS

	// TODO tickLeash
	// TODO checkElasticInteractions (angularMomentum needs more counterparts)
	// TODO computeElasticInteraction
	// TODO getQuadLeashOffsets
	// TODO createQuadLeashOffsets
	// TODO getLeashOffset

	@Redirect(method = "leashableInArea(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Ljava/util/function/Predicate;)Ljava/util/List;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;ofSize(Lnet/minecraft/world/phys/Vec3;DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB leashableInArea(Vec3 center, double sizeX, double sizeY, double sizeZ) {
		return AABB4.ofSize((Vec4) center, sizeX, sizeY, sizeZ, sizeZ);
	}

	// TODO LeashData.angularMomentum (vanilla only accounts for yRot)
	// TODO Wrench.torqueFromForce (also yRot-only)
	// TODO Wrench.accumulate
}
