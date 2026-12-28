package com.iluha168.mc4d.mixin.net.minecraft.world.entity.monster;

import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.mixin.net.minecraft.world.entity.LivingEntityMixin;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Shulker.class)
abstract class ShulkerMixin extends LivingEntityMixin {
	@Shadow
	@Final
	protected static EntityDataAccessor<Byte> DATA_PEEK_ID;

	@Shadow
	@Final
	private static int TELEPORT_STEPS;

	@Shadow
	private @Nullable BlockPos clientOldAttachPosition;

	@Shadow
	private int clientSideTeleportInterpolation;

	// TODO everything

	@Redirect(method = "getProgressDeltaAabb", at = @At(
		value = "NEW",
		target = "(DDDDDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB getProgressDeltaAabb_boundsAtBottomCenter(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
		return new AABB4(
			minX, minY, minZ, minZ,
			maxX, maxY, maxZ, maxZ
		);
	}
	@Redirect(method = "getProgressDeltaAabb", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;expandTowards(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB getProgressDeltaAabb_expandTowards(
		AABB instance, double xa, double ya, double za,
		@Local(argsOnly = true, name = "size") float size,
		@Local(argsOnly = true, name = "direction") Direction direction,
		@Local(name = "maxMovement") double maxMovement
	) {
		return ((AABB4) instance).expandTowards(xa, ya, za, Direction4.as(direction).getStepW() * maxMovement * size);
	}
	@Redirect(method = "getProgressDeltaAabb", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;contract(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB getProgressDeltaAabb_contract(
		AABB instance, double xa, double ya, double za,
		@Local(argsOnly = true, name = "size") float size,
		@Local(argsOnly = true, name = "direction") Direction direction,
		@Local(name = "minMovement") double minMovement
	) {
		return ((AABB4) instance).contract(xa, ya, za, -Direction4.as(direction).getStepW() * (1.0 + minMovement) * size);
	}
	@Redirect(method = "getProgressDeltaAabb", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;move(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB getProgressDeltaAabb_move(AABB instance, double xa, double ya, double za, @Local(argsOnly = true, name = "position") Vec3 position) {
		return ((AABB4) instance).move(xa, ya, za, ((Vec4) position).w);
	}

	// TODO everything

	@SuppressWarnings({"RedundantMethodOverride", "deprecation"})
	@Overwrite
	@Deprecated
	public void setPos(double x, double y, double z) {
		throw Err4.arguments3("Entity4#setPos");
	}
	@Override
	public void setPos(double x, double y, double z, double w) {
		final BlockPos oldPos = this.blockPosition();
		if (this.isPassenger()) {
			super.setPos(x, y, z, w);
		} else {
			super.setPos(Mth.floor(x) + 0.5, Mth.floor(y + 0.5), Mth.floor(z) + 0.5, Mth.floor(w) + 0.5);
		}

		if (this.tickCount != 0) {
			final BlockPos pos = this.blockPosition();
			if (!pos.equals(oldPos)) {
				this.entityData.set(DATA_PEEK_ID, (byte) 0);
				this.needsSync = true;
				//noinspection resource
				if (this.level().isClientSide() && !this.isPassenger() && !pos.equals(this.clientOldAttachPosition)) {
					this.clientOldAttachPosition = oldPos;
					this.clientSideTeleportInterpolation = TELEPORT_STEPS;
					this.xOld = this.getX();
					this.yOld = this.getY();
					this.zOld = this.getZ();
					this.wOld = this.getW();
				}
			}
		}
	}

	// TODO everything
}
