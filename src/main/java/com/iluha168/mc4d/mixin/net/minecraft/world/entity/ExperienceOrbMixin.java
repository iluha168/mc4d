package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.level.CollisionGetter4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.RotationVec;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin extends EntityMixin {
	@Shadow
	private @Nullable Player followingPlayer;

	@Shadow
	@Final
	private RandomSource synchronizedRandom;

	@Inject(method = "<init>(Lnet/minecraft/world/level/Level;DDDI)V", at = @At("HEAD"))
	private static void init_ban(Level level, double x, double y, double z, int value, CallbackInfo ci) {
		// "Use the other constructor", basically.
		throw Err4.arguments3("ExperienceOrb#<init>(Level, Vec4, Vec4, int)");
	}

	@Inject(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/ExperienceOrb;setYRot(F)V"
	))
	void init_setWRot(CallbackInfo ci) {
		this.setWRot(RotationVec.randomWRotDeg(this.random));
	}
	@ModifyExpressionValue(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)V", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 init_randomMovement(Vec3 original) {
		return new Vec4(original.x, original.y, original.z, (this.random.nextDouble() * 0.2 - 0.1) * 2.0);
	}


	@Redirect(method = "unstuckIfPossible", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 unstuckIfPossible_add(Vec3 position, double x, double y, double z) {
		return ((Vec4) position).add(x, y, z, z);
	}
	@Redirect(method = "unstuckIfPossible", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;ofSize(Lnet/minecraft/world/phys/Vec3;DDD)Lnet/minecraft/world/phys/AABB;"
	))
	AABB unstuckIfPossible_ofSize(Vec3 center, double sizeX, double sizeY, double sizeZ) {
		return AABB4.ofSize((Vec4) center, sizeX, sizeY, sizeZ, sizeZ);
	}
	@Redirect(method = "unstuckIfPossible", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;findFreePosition(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/Vec3;DDD)Ljava/util/Optional;"
	))
	Optional<Vec3> unstuckIfPossible_findFreePosition(
		Level instance, Entity source, VoxelShape allowedCenters, Vec3 preferredCenter, double sizeX, double sizeY, double sizeZ
	) {
		return ((CollisionGetter4) instance).findFreePosition(source, allowedCenters, preferredCenter, sizeX, sizeY, sizeZ, sizeZ);
	}
	@Redirect(method = "lambda$unstuckIfPossible$0", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 unstuckIfPossible_lambda_add(Vec3 position, double x, double y, double z) {
		return ((Vec4) position).add(x, y, z, z);
	}

	@Redirect(method = "tick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/ExperienceOrb;setDeltaMovement(DDD)V"
	))
	void tick_setDeltaMovement(ExperienceOrb instance, double xd, double yd, double zd) {
		instance.setDeltaMovement(new Vec4(xd, yd, zd, (this.synchronizedRandom.nextFloat() - this.synchronizedRandom.nextFloat()) * 0.2F));
	}
	@Redirect(method = "tick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/ExperienceOrb;moveTowardsClosestSpace(DDD)V"
	))
	void tick_moveTowardsClosestSpace(ExperienceOrb instance, double x, double y, double z) {
		this.moveTowardsClosestSpace(x, y, z, this.getW());
	}
	@ModifyExpressionValue(method = "tick", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 tick_bounce(Vec3 original) {
		return new Vec4(original.x, original.y, original.z, ((Vec4) this.getDeltaMovement()).w);
	}

	@ModifyExpressionValue(method = "followNearbyPlayer", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 followNearbyPlayer(Vec3 original) {
		//noinspection DataFlowIssue
		return new Vec4(original.x, original.y, original.z, ((Entity4) this.followingPlayer).getW() - this.getW());
	}

	@Redirect(method = "tryMergeToExisting", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;ofSize(Lnet/minecraft/world/phys/Vec3;DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB tryMergeToExisting(Vec3 center, double sizeX, double sizeY, double sizeZ) {
		return AABB4.ofSize((Vec4) center, sizeX, sizeY, sizeZ, sizeZ);
	}

	@Redirect(method = "setUnderwaterMovement", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/ExperienceOrb;setDeltaMovement(DDD)V"
	))
	void setUnderwaterMovement(ExperienceOrb instance, double xd, double yd, double zd, @Local(name = "movement") Vec3 movement) {
		instance.setDeltaMovement(new Vec4(xd, yd, zd, ((Vec4) movement).w * 0.99F));
	}
}
