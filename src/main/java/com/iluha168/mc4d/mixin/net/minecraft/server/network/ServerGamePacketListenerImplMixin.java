package com.iluha168.mc4d.mixin.net.minecraft.server.network;

import com.iluha168.mc4d.api.net.minecraft.server.network.ServerGamePacketListenerImpl4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.PositionMoveRotation4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.Set;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin extends ServerCommonPacketListenerImpl implements ServerGamePacketListenerImpl4 {
	public ServerGamePacketListenerImplMixin(MinecraftServer server, Connection connection, CommonListenerCookie cookie) {
		super(server, connection, cookie);
	}

	@Shadow
	@Final
	private static Logger LOGGER;

	@Shadow
	public ServerPlayer player;

	@Shadow
	private double firstGoodX, firstGoodY, firstGoodZ;
	@Unique
	private double firstGoodW;

	@Shadow
	private double lastGoodX, lastGoodY, lastGoodZ;
	@Unique
	private double lastGoodW;

	@Shadow
	private @Nullable Vec3 awaitingPositionFromClient;

	@Shadow
	private boolean clientIsFloating;

	@Shadow
	private int receivedMovePacketCount;

	@Shadow
	private int knownMovePacketCount;

	@Shadow
	private static double clampHorizontal(double value) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private static double clampVertical(double value) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private boolean noBlocksAround(Entity entity) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private boolean shouldCheckPlayerMovement(boolean isFallFlying) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private void forceSendPlayerSupportBlocks() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	public abstract void teleport(PositionMoveRotation destination, Set<Relative> relatives);

	@Shadow
	private void handlePlayerKnownMovement(Vec3 movement) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	// TODO tickPlayer vehicleFirstGoodW, vehicleLastGoodW
	@Definition(id = "zo", field = "Lnet/minecraft/server/level/ServerPlayer;zo:D")
	@Definition(id = "getZ", method = "Lnet/minecraft/server/level/ServerPlayer;getZ()D")
	@Definition(id = "player", field = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;player:Lnet/minecraft/server/level/ServerPlayer;")
	@Expression("this.player.zo = this.player.getZ()")
	@Inject(method = "tickPlayer", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tickPlayer_wo(CallbackInfoReturnable<Boolean> cir) {
		this.player.setWO(this.player.getW());
	}
	@Redirect(method = "tickPlayer", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerPlayer;absSnapTo(DDDFF)V"
	))
	void tickPlayer_absSnapTo(ServerPlayer player, double x, double y, double z, float yRot, float xRot) {
		player.absSnapTo(x, y, z, this.firstGoodW, yRot, xRot, player.getWRot(), player.getVRot());
	}

	@Inject(method = "resetPosition", at = @At("TAIL"))
	void resetPosition(CallbackInfo ci) {
		this.firstGoodW = this.lastGoodW = this.player.getW();
	}

	@Overwrite
	@Deprecated
	private static boolean containsInvalidValues(double x, double y, double z, float yRot, float xRot) {
		throw Err4.arguments3(null);
	}
	@Unique
	private static boolean containsInvalidValues(double x, double y, double z, double w, float yRot, float xRot, float wRot, float vRot) {
		return Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z) || Double.isNaN(w)
			|| !Float.isFinite(yRot) || !Float.isFinite(xRot) || !Float.isFinite(wRot) || !Float.isFinite(vRot);
	}

	// TODO handleMoveVehicle
	@Redirect(method = "handleMoveVehicle", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;containsInvalidValues(DDDFF)Z"
	))
	boolean handleMoveVehicle_containsInvalidValues(
		double x, double y, double z, float yRot, float xRot,
		@Local(name = "movingTo") PositionAndRotation movingTo
	) {
		return containsInvalidValues(x, y, z, ((Vec4) movingTo.position()).w, yRot, xRot, movingTo.wRot(), movingTo.vRot());
	}

	@Inject(method = "resyncPlayerWithVehicle", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerPlayer;getYHeadRot()F"
	))
	void resyncPlayerWithVehicle_oldRot(
		Entity vehicle, CallbackInfo ci,
		@Share("wHeadRot") LocalFloatRef wHeadRot,
		@Share("wRot") LocalFloatRef wRot,
		@Share("vRot") LocalFloatRef vRot
	) {
		wRot.set(this.player.getWRot());
		vRot.set(this.player.getVRot());
		wHeadRot.set(this.player.getWHeadRot());
	}
	@Redirect(method = "resyncPlayerWithVehicle", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerPlayer;setYHeadRot(F)V"
	))
	void resyncPlayerWithVehicle_setYHeadRot(
		ServerPlayer instance, float yHeadRot,
		@Share("wHeadRot") LocalFloatRef wHeadRot,
		@Share("wRot") LocalFloatRef wRot,
		@Share("vRot") LocalFloatRef vRot
	) {
		instance.setWRot(wRot.get());
		instance.setVRot(vRot.get());
		instance.setYHeadRot(yHeadRot, wHeadRot.get());
	}
	@Definition(id = "player", field = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;player:Lnet/minecraft/server/level/ServerPlayer;")
	@Definition(id = "zo", field = "Lnet/minecraft/server/level/ServerPlayer;zo:D")
	@Definition(id = "oldPos", local = @Local(type = Vec3.class, name = "oldPos"))
	@Definition(id = "z", field = "Lnet/minecraft/world/phys/Vec3;z:D")
	@Expression("this.player.zo = oldPos.z")
	@Inject(method = "resyncPlayerWithVehicle", at = @At("MIXINEXTRAS:EXPRESSION"))
	void resyncPlayerWithVehicle_wo(Entity vehicle, CallbackInfo ci, @Local(name = "oldPos") Vec3 oldPos) {
		this.player.setWO(((Vec4) oldPos).w);
	}

	@Redirect(method = "handleAcceptTeleportPacket", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;containsInvalidValues(DDDFF)Z"
	))
	boolean handleAcceptTeleportPacket_containsInvalidValues(
		double x, double y, double z, float yRot, float xRot,
		@Local(argsOnly = true, name = "packet") ServerboundAcceptTeleportationPacket packet
	) {
		return containsInvalidValues(x, y, z, packet.w(), yRot, xRot, packet.wRot(), packet.vRot());
	}
	@Redirect(method = "handleAcceptTeleportPacket", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerPlayer;absSnapTo(DDDFF)V"
	))
	void handleAcceptTeleportPacket_absSnapTo(ServerPlayer player, double x, double y, double z, float yRot, float xRot) {
		assert this.awaitingPositionFromClient != null;
		final double w = ((Vec4) this.awaitingPositionFromClient).w;
		player.absSnapTo(x, y, z, w, yRot, xRot, player.getWRot(), player.getVRot());
		this.lastGoodW = w;
	}
	@Redirect(method = "handleAcceptTeleportPacket", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;handlePlayerPositionChange(DDDFFZZ)V"
	))
	void handleAcceptTeleportPacket_handlePlayerPositionChange(
		ServerGamePacketListenerImpl instance,
		double requestedX, double requestedY, double requestedZ, float requestedYRot, float requestedXRot, boolean isOnGround, boolean horizontalCollision,
		@Local(argsOnly = true, name = "packet") ServerboundAcceptTeleportationPacket packet
	) {
		this.handlePlayerPositionChange(requestedX, requestedY, requestedZ, packet.w(), requestedYRot, requestedXRot, packet.wRot(), packet.vRot(), isOnGround, horizontalCollision);
	}

	@Redirect(method = "handleMovePlayer", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;containsInvalidValues(DDDFF)Z"
	))
	boolean handleMovePlayer_containsInvalidValues(
		double x, double y, double z, float yRot, float xRot,
		@Local(argsOnly = true, name = "packet") ServerboundMovePlayerPacket packet
	) {
		return containsInvalidValues(x, y, z, packet.getW(0.0), yRot, xRot, packet.getWRot(0.0F), packet.getVRot(0.0F));
	}
	@Redirect(method = "handleMovePlayer", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerPlayer;absSnapRotationTo(FF)V"
	))
	void handleMovePlayer_absSnapRotationTo(
		ServerPlayer player, float yRot, float xRot,
		@Local(argsOnly = true, name = "packet") ServerboundMovePlayerPacket packet
	) {
		player.absSnapRotationTo(
			yRot, xRot,
			Mth.wrapDegrees(packet.getWRot(player.getWRot())),
			Mth.wrapDegrees(packet.getVRot(player.getVRot()))
		);
	}
	@Redirect(method = "handleMovePlayer", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;handlePlayerPositionChange(DDDFFZZ)V"
	))
	void handleMovePlayer_handlePlayerPositionChange(
		ServerGamePacketListenerImpl instance,
		double requestedX, double requestedY, double requestedZ, float requestedYRot, float requestedXRot, boolean isOnGround, boolean horizontalCollision,
		@Local(argsOnly = true, name = "packet") ServerboundMovePlayerPacket packet
	) {
		this.handlePlayerPositionChange(
			requestedX, requestedY, requestedZ, packet.getW(this.player.getW()),
			requestedYRot, requestedXRot, packet.getWRot(this.player.getWRot()), packet.getVRot(this.player.getVRot()),
			isOnGround, horizontalCollision
		);
	}

	@Overwrite
	@Deprecated
	private void handlePlayerPositionChange(
		double requestedX, double requestedY, double requestedZ, float requestedYRot, float requestedXRot, boolean isOnGround, boolean horizontalCollision
	) {
		throw Err4.arguments3(null);
	}
	@Unique
	private void handlePlayerPositionChange(
		double requestedX, double requestedY, double requestedZ, double requestedW,
		float requestedYRot, float requestedXRot, float requestedWRot, float requestedVRot,
		boolean isOnGround, boolean horizontalCollision
	) {
		final double targetX = clampHorizontal(requestedX);
		final double targetY = clampVertical(requestedY);
		final double targetZ = clampHorizontal(requestedZ);
		final double targetW = clampHorizontal(requestedW);
		final float targetYRot = Mth.wrapDegrees(requestedYRot);
		final float targetXRot = Mth.wrapDegrees(requestedXRot);
		final float targetWRot = Mth.wrapDegrees(requestedWRot);
		final float targetVRot = Mth.wrapDegrees(requestedVRot);


		if (this.player.isPassenger()) {
			this.player.absSnapTo(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getW(), targetYRot, targetXRot, targetWRot, targetVRot);
			//noinspection resource
			this.player.level().getChunkSource().move(this.player);
		} else {
			final Vec4 start = (Vec4) this.player.position();
			double xDist = targetX - this.firstGoodX;
			double yDist = targetY - this.firstGoodY;
			double zDist = targetZ - this.firstGoodZ;
			double wDist = targetW - this.firstGoodW;
			final double expectedDist = this.player.getDeltaMovement().lengthSqr();
			double movedDist = xDist * xDist + yDist * yDist + zDist * zDist + wDist * wDist;
			if (this.player.isSleeping()) {
				if (movedDist > 1.0) {
					this.teleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getW(), targetYRot, targetXRot, targetWRot, targetVRot);
				}
			} else {
				final boolean isFallFlying = this.player.isFallFlying();
				final ServerLevel level = this.player.level();
				if (level.tickRateManager().runsNormally()) {
					this.receivedMovePacketCount++;
					int deltaPackets = this.receivedMovePacketCount - this.knownMovePacketCount;
					if (deltaPackets > 5) {
						LOGGER.debug("{} is sending move packets too frequently ({} packets since last tick)", this.player.getPlainTextName(), deltaPackets);
						deltaPackets = 1;
					}

					if (this.shouldCheckPlayerMovement(isFallFlying)) {
						final float metersPerTick = isFallFlying ? 300.0F : 100.0F;
						if (movedDist - expectedDist > metersPerTick * deltaPackets) {
							LOGGER.warn("{} moved too quickly! {},{},{},{}", this.player.getPlainTextName(), xDist, yDist, zDist, wDist);
							this.teleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getW(), this.player.getYRot(), this.player.getXRot(), this.player.getWRot(), this.player.getVRot());
							return;
						}
					}
				}

				final AABB oldAABB = this.player.getBoundingBox();
				xDist = targetX - this.lastGoodX;
				yDist = targetY - this.lastGoodY;
				zDist = targetZ - this.lastGoodZ;
				wDist = targetW - this.lastGoodW;
				final boolean movedUpwards = yDist > 0.0;
				if (this.player.onGround() && !isOnGround && movedUpwards) {
					this.player.jumpFromGround();
				}

				@SuppressWarnings("BooleanVariableAlwaysNegated")
				final boolean playerStandsOnSomething = this.player.verticalCollisionBelow;
				this.player.move(MoverType.PLAYER, new Vec4(xDist, yDist, zDist, wDist));
				if (isOnGround && !playerStandsOnSomething) {
					this.forceSendPlayerSupportBlocks();
				}

				final double oyDist = yDist;
				xDist = targetX - this.player.getX();
				yDist = targetY - this.player.getY();
				if (yDist > -0.5 || yDist < 0.5) yDist = 0.0;
				zDist = targetZ - this.player.getZ();
				wDist = targetW - this.player.getW();

				movedDist = xDist * xDist + yDist * yDist + zDist * zDist + wDist * wDist;
				@SuppressWarnings("BooleanVariableAlwaysNegated")
				boolean fail = false;
				if (!this.player.isChangingDimension()
					&& movedDist > 0.0625
					&& !this.player.isSleeping()
					&& !this.player.isCreative()
					&& !this.player.isSpectator()
					&& !this.player.isInPostImpulseGraceTime()) {
					fail = true;
					LOGGER.warn("{} moved wrongly!", this.player.getPlainTextName());
				}

				if (this.player.noPhysics
					|| this.player.isSleeping()
					|| (!fail || !level.noCollision(this.player, oldAABB))
					&& !this.isEntityCollidingWithAnythingNew(level, this.player, oldAABB, targetX, targetY, targetZ, targetW)) {
					this.player.absSnapTo(targetX, targetY, targetZ, targetW, targetYRot, targetXRot, targetWRot, targetVRot);
					final boolean isAutoSpinAttack = this.player.isAutoSpinAttack();
					this.clientIsFloating = oyDist >= -0.03125
						&& !playerStandsOnSomething
						&& !this.player.isSpectator()
						&& !this.server.allowFlight()
						&& !this.player.mayFly() // Neo: check creative flight attribute
						&& !this.player.hasEffect(MobEffects.LEVITATION)
						&& !isFallFlying
						&& !isAutoSpinAttack
						&& this.noBlocksAround(this.player);
					//noinspection resource
					this.player.level().getChunkSource().move(this.player);
					final Vec4 clientDeltaMovement = (Vec4) this.player.position().subtract(start);
					this.player.setOnGroundWithMovement(isOnGround, horizontalCollision, clientDeltaMovement);
					this.player.updateFallDistanceAndCheckFallDamageForClientControlledEntity(clientDeltaMovement, isOnGround);
					this.handlePlayerKnownMovement(clientDeltaMovement);
					if (movedUpwards) {
						this.player.resetFallDistance();
					}

					if (isOnGround
						|| this.player.hasLandedInLiquid()
						|| this.player.onClimbable()
						|| this.player.isSpectator()
						|| isFallFlying
						|| isAutoSpinAttack) {
						this.player.tryResetCurrentImpulseContext();
					}

					this.player.checkMovementStatistics(clientDeltaMovement.x, clientDeltaMovement.y, clientDeltaMovement.z, clientDeltaMovement.w);
					this.lastGoodX = this.player.getX();
					this.lastGoodY = this.player.getY();
					this.lastGoodZ = this.player.getZ();
					this.lastGoodW = this.player.getW();
				} else {
					this.teleport(start.x, start.y, start.z, start.w, targetYRot, targetXRot, targetWRot, targetVRot);
					this.player.updateFallDistanceAndCheckFallDamageForClientControlledEntity(this.player.position().subtract(start), isOnGround);
					this.player.removeLatestMovementRecording();
				}
			}
		}
	}

	@ModifyArg(method = "forceSendPlayerSupportBlocks", at = @At(
		value = "INVOKE",
		target = "Ljava/util/stream/Stream;of([Ljava/lang/Object;)Ljava/util/stream/Stream;"
	))
	Object[] forceSendPlayerSupportBlocks(Object[] corners, @Local(name = "box") AABB box, @Local(name = "justBelow") double justBelow) {
		final AABB4 box4 = (AABB4) box;
		return new Vec4[]{
			new Vec4(box.minX, justBelow, box.minZ, box4.minW),
			new Vec4(box.maxX, justBelow, box.minZ, box4.minW),
			new Vec4(box.minX, justBelow, box.maxZ, box4.minW),
			new Vec4(box.maxX, justBelow, box.maxZ, box4.minW),
			new Vec4(box.minX, justBelow, box.minZ, box4.maxW),
			new Vec4(box.maxX, justBelow, box.minZ, box4.maxW),
			new Vec4(box.minX, justBelow, box.maxZ, box4.maxW),
			new Vec4(box.maxX, justBelow, box.maxZ, box4.maxW)
		};
	}

	@Redirect(method = "updateAwaitingTeleport", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;teleport(DDDFF)V"
	))
	void updateAwaitingTeleport(ServerGamePacketListenerImpl instance, double x, double y, double z, float yRot, float xRot) {
		//noinspection DataFlowIssue
		instance.teleport(
			x, y, z, ((Vec4) this.awaitingPositionFromClient).w,
			yRot, xRot, this.player.getWRot(), this.player.getVRot()
		);
	}

	@Overwrite
	@Deprecated
	private boolean isEntityCollidingWithAnythingNew(LevelReader level, Entity entity, AABB oldAABB, double newX, double newY, double newZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private boolean isEntityCollidingWithAnythingNew(LevelReader level, Entity entity, AABB oldAABB, double newX, double newY, double newZ, double newW) {
		final AABB4 newAABB = ((AABB4) entity.getBoundingBox()).move(
			newX - entity.getX(), newY - entity.getY(), newZ - entity.getZ(), newW - entity.getW()
		);
		final Iterable<VoxelShape> newCollisions = level.getPreMoveCollisions(entity, newAABB.deflate(Mth.EPSILON), oldAABB.getBottomCenter());
		final VoxelShape oldShape = Shapes.create(oldAABB.deflate(Mth.EPSILON));

		for (final VoxelShape shape : newCollisions) {
			if (!Shapes.joinIsNotEmpty(shape, oldShape, BooleanOp.AND)) {
				return true;
			}
		}

		return false;
	}

	@Overwrite
	@Deprecated
	public void teleport(double x, double y, double z, float yRot, float xRot) {
		throw Err4.arguments3("ServerGamePacketListenerImpl4#teleport");
	}
	@Override
	public void teleport(double x, double y, double z, double w, float yRot, float xRot, float wRot, float vRot) {
		this.teleport(PositionMoveRotation4.from(new Vec4(x, y, z, w), Vec4.ZERO, yRot, xRot, wRot, vRot), Collections.emptySet());
	}

	@Definition(id = "abs", method = "Ljava/lang/Math;abs(D)D")
	@Definition(id = "distance", local = @Local(type = Vec3.class, name = "distance"))
	@Definition(id = "z", method = "Lnet/minecraft/world/phys/Vec3;z()D")
	@Expression("abs(distance.z()) < 1.0000001")
	@ModifyExpressionValue(method = "handleUseItemOn", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean handleUseItemOn(boolean original, @Local(name = "distance") Vec3 distance) {
		return original && Math.abs(((Vec4) distance).w) < 1.0000001;
	}

	@Definition(id = "targetYRot", local = @Local(type = float.class, name = "targetYRot"))
	@Expression("targetYRot = ?")
	@Inject(method = "handleUseItem", at = @At("MIXINEXTRAS:EXPRESSION"))
	void handleUseItem_targetWRot(
		ServerboundUseItemPacket packet, CallbackInfo ci,
		@Share("targetWRot") LocalFloatRef targetWRot,
		@Share("targetVRot") LocalFloatRef targetVRot
	) {
		targetWRot.set(Mth.wrapDegrees(packet.wRot()));
		targetVRot.set(Mth.wrapDegrees(packet.vRot()));
	}
	@Definition(id = "targetYRot", local = @Local(type = float.class, name = "targetYRot"))
	@Expression("targetYRot != ?")
	@ModifyExpressionValue(method = "handleUseItem", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean handleUseItem_targetRotChanged(
		boolean original,
		@Share("targetWRot") LocalFloatRef targetWRot,
		@Share("targetVRot") LocalFloatRef targetVRot
	) {
		return original || targetWRot.get() != this.player.getWRot() || targetVRot.get() != this.player.getVRot();
	}
	@Redirect(method = "handleUseItem", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerPlayer;absSnapRotationTo(FF)V"
	))
	void handleUseItem_absSnapRotationTo(
		ServerPlayer instance, float yRot, float xRot,
		@Share("targetWRot") LocalFloatRef targetWRot,
		@Share("targetVRot") LocalFloatRef targetVRot
	) {
		instance.absSnapRotationTo(yRot, xRot, targetWRot.get(), targetVRot.get());
	}

	// TODO handleTeleportToEntityPacket
}
