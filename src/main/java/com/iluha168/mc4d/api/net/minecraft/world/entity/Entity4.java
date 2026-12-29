package com.iluha168.mc4d.api.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Set;

/**
 * All {@link net.minecraft.world.entity.Entity} instances implement this interface.
 */
public interface Entity4 {
	default void setWO(double wo) { throw Err4.unimplemented(); }
	default double getWO() { throw Err4.unimplemented(); }

	default void setWOld(double wOld) { throw Err4.unimplemented(); }
	default double wOld() { throw Err4.unimplemented(); }

	default float getWRot() { throw Err4.unimplemented(); }
	default void setWRot(float wRot) { throw Err4.unimplemented(); }
	default float getWRotO() { throw Err4.unimplemented(); }
	default void setWRotO(float wRotO) { throw Err4.unimplemented(); }
	default float getWRot(float partialTick) { throw Err4.unimplemented(); }
	default float getViewWRot(float partialTick) { throw Err4.unimplemented(); }

	default float getVRot() { throw Err4.unimplemented(); }
	default void setVRot(float vRot) { throw Err4.unimplemented(); }
	default float getVRotO() { throw Err4.unimplemented(); }
	default void setVRotO(float vRotO) { throw Err4.unimplemented(); }
	default float getVRot(float partialTick) { throw Err4.unimplemented(); }
	default float getViewVRot(float partialTick) { throw Err4.unimplemented(); }

	default void syncPacketPositionCodec(double x, double y, double z, double w) { throw Err4.unimplemented(); }

	default void setRot(float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }

	default void setPos(double x, double y, double z, double w) { throw Err4.unimplemented(); }

	default void turn(double xo, double yo, double wo, double vo) { throw Err4.unimplemented(); }

	default boolean isFree(double xa, double ya, double za, double wa) { throw Err4.unimplemented(); }

	static Vec4 getInputVector(Vec4 input, float speed, float yRot, float wRot, float vRot) {
		final double length = input.lengthSqr();
		if (length < AABB4.EPSILON) {
			return Vec4.ZERO;
		}
		final Vec4 movement = (length > 1.0 ? input.normalize() : input).scale(speed);
		final float vSin = Mth.sin(vRot * Mth.DEG_TO_RAD);
		final float vCos = Mth.cos(vRot * Mth.DEG_TO_RAD);
		final double adjustedMovementX = movement.x * vCos + movement.w * vSin;
		final double adjustedMovementW = movement.w * vCos - movement.x * vSin;
		final float wSin = Mth.sin(wRot * Mth.DEG_TO_RAD);
		final float wCos = Mth.cos(wRot * Mth.DEG_TO_RAD);
		final double adjustedMovementZ = movement.z * wCos - adjustedMovementW * wSin;
		final float ySin = Mth.sin(yRot * Mth.DEG_TO_RAD);
		final float yCos = Mth.cos(yRot * Mth.DEG_TO_RAD);
		return new Vec4(
			adjustedMovementX * yCos - adjustedMovementZ * ySin,
			movement.y,
			adjustedMovementZ * yCos + adjustedMovementX * ySin,
			movement.z * wSin + adjustedMovementW * wCos
		);
	}

	default void absSnapTo(double x, double y, double z, double w) { throw Err4.unimplemented(); }
	default void absSnapTo(double x, double y, double z, double w, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
	default void absSnapRotationTo(float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }

	default void snapTo(double x, double y, double z, double w) { throw Err4.unimplemented(); }
	default void snapTo(BlockPos spawnPos, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
	default void snapTo(Vec3 spawnPos, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
	default void snapTo(double x, double y, double z, double w, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }

	default void setOldPosAndRot(Vec3 position, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }

	default double distanceToSqr(double x2, double y2, double z2, double w2) { throw Err4.unimplemented(); }

	default void push(double xa, double ya, double za, double wa) { throw Err4.unimplemented(); }

	static Vec4 calculateViewVector(float xRot, float yRot, float wRot) {
		return Vec4.directionFromRotation(xRot, yRot, wRot);
	}

	default boolean shouldRender(double camX, double camY, double camZ, double camW) { throw Err4.unimplemented(); }

	default void moveOrInterpolateTo(PositionPath position, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
	default void moveOrInterpolateTo(Vec3 position, float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
	default void moveOrInterpolateTo(float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }
	default void moveOrInterpolateTo(@Nullable PositionPath position, float yRot, float xRot, float wRot, float vRot, boolean hasRotation) { throw Err4.unimplemented(); }

	default void lerpHeadTo(float yHeadRot, float wHeadRot) { throw Err4.unimplemented(); }

	default void moveTowardsClosestSpace(double x, double y, double z, double w) { throw Err4.unimplemented(); }

	default float getWHeadRot() { throw Err4.unimplemented(); }
	default void setYHeadRot(float yHeadRot, float wHeadRot) { throw Err4.unimplemented(); }
	default void setYBodyRot(float yBodyRot, float wBodyRot) { throw Err4.unimplemented(); }

	default void forceSetRotation(float yRot, boolean relativeY, float xRot, boolean relativeX, float wRot, boolean relativeW, float vRot, boolean relativeV) { throw Err4.unimplemented(); }

	default boolean teleportTo(ServerLevel level, double x, double y, double z, double w, Set<Relative> relatives, float newYRot, float newXRot, float newWRot, float newVRot, boolean resetCamera) { throw Err4.unimplemented(); }
	default void dismountTo(double x, double y, double z, double w) { throw Err4.unimplemented(); }
	default void teleportTo(double x, double y, double z, double w) { throw Err4.unimplemented(); }
	default void teleportRelative(double dx, double dy, double dz, double dw) { throw Err4.unimplemented(); }

	static Vec4 getCollisionHorizontalEscapeVector(double colliderWidth, double collidingWidth, float yRot, float wRot) {
		final double distance = (colliderWidth + collidingWidth + Mth.EPSILON) / 2.0;
		final float wCos = Mth.cos(wRot * Mth.DEG_TO_RAD);
		final float directionX = -Mth.sin(yRot * Mth.DEG_TO_RAD) * wCos;
		final float directionZ = Mth.cos(yRot * Mth.DEG_TO_RAD) * wCos;
		final float directionW = Mth.sin(wRot * Mth.DEG_TO_RAD);
		final float scale = Math.max(Math.max(Math.abs(directionX), Math.abs(directionZ)), Math.abs(directionW));
		return new Vec4(directionX * distance / scale, 0.0, directionZ * distance / scale, directionW * distance / scale);
	}

	default void setDeltaMovement(double xd, double yd, double zd, double wd) { throw Err4.unimplemented(); }
	default void addDeltaMovement(double xd, double yd, double zd, double wd) { throw Err4.unimplemented(); }

	default int getBlockW() { throw Err4.unimplemented(); }
	default double getW() { throw Err4.unimplemented(); }
	default double getW(double progress) { throw Err4.unimplemented(); }
	default double getRandomW(double spread) { throw Err4.unimplemented(); }

	default void setPosRaw(double x, double y, double z, double w) { throw Err4.unimplemented(); }
}
