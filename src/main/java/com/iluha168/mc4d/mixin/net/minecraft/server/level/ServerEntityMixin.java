package com.iluha168.mc4d.mixin.net.minecraft.server.level;

import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket4;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundMoveEntityPacket4;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundRotateHeadPacket4;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.VecDelta4;
import com.iluha168.mc4d.api.net.minecraft.server.level.ServerEntity4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalByteRef;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerEntity.class)
abstract class ServerEntityMixin implements ServerEntity4 {
	@Shadow
	@Final
	private VecDeltaCodec positionCodec;
	@Shadow
	@Final
	private Entity entity;
	@Shadow
	@Final
	private ServerEntity.Synchronizer synchronizer;

	@Shadow
	protected abstract void sendDirtyEntityData();

	@Shadow
	private boolean isFullPrecisionEncodingRequired(Vec3 pos, VecDelta delta) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private Vec3 lastSentMovement;
	@Shadow
	@Final
	private static double TOLERANCE_LEVEL_POSITION;
	@Shadow
	private int tickCount;
	@Shadow
	@Final
	public static int FORCED_POS_UPDATE_PERIOD;
	@Shadow
	@Final
	private static int FORCED_TELEPORT_PERIOD;
	@Shadow
	private int teleportDelay;
	@Shadow
	private boolean wasRiding;
	@Shadow
	private boolean wasOnGround;
	@Shadow
	private byte lastSentYRot;
	@Shadow
	private byte lastSentXRot;
	@Unique
	private byte lastSentWRot;
	@Unique
	private byte lastSentVRot;
	@Unique
	private byte lastSentWHeadRot;

	@Inject(method = "<init>", at = @At("TAIL"))
	void init(CallbackInfo ci) {
		final Entity4 entity4 = (Entity4) this.entity;
		this.lastSentWRot = Mth.packDegrees(entity4.getWRot());
		this.lastSentVRot = Mth.packDegrees(entity4.getVRot());
		this.lastSentWHeadRot = Mth.packDegrees(entity4.getWHeadRot());
	}

	@Definition(id = "packDegrees", method = "Lnet/minecraft/util/Mth;packDegrees(F)B")
	@Definition(id = "getXRot", method = "Lnet/minecraft/world/entity/Entity;getXRot()F")
	@Expression("packDegrees(?.getXRot())")
	@ModifyExpressionValue(method = "sendChanges", at = @At("MIXINEXTRAS:EXPRESSION"))
	byte sendChanges_wRotn_vRotn(
		byte xRotn,
		@Share("wRotn") LocalByteRef wRotn,
		@Share("vRotn") LocalByteRef vRotn
	) {
		final Entity4 entity4 = (Entity4) this.entity;
		wRotn.set(Mth.packDegrees(entity4.getWRot()));
		vRotn.set(Mth.packDegrees(entity4.getVRot()));
		return xRotn;
	}
	@Definition(id = "abs", method = "Ljava/lang/Math;abs(I)I")
	@Definition(id = "lastSentXRot", field = "Lnet/minecraft/server/level/ServerEntity;lastSentXRot:B")
	@Expression("abs(? - this.lastSentXRot) >= 1")
	@ModifyExpressionValue(method = "sendChanges", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean sendChanges_shouldSendRotation(
		boolean original,
		@Share("wRotn") LocalByteRef wRotn,
		@Share("vRotn") LocalByteRef vRotn
	) {
		return original || Math.abs(wRotn.get() - this.lastSentWRot) >= 1 || Math.abs(vRotn.get() - this.lastSentVRot) >= 1;
	}
	// "this.lastSentXRot =" is covered by sendChanges_lastSentWRot
	@Definition(id = "handleMinecartPosRot", method = "Lnet/minecraft/server/level/ServerEntity;handleMinecartPosRot(Lnet/minecraft/world/entity/vehicle/minecart/NewMinecartBehavior;BBZ)V")
	@Expression("this.handleMinecartPosRot(?, ?, ?, ?)")
	@Redirect(method = "sendChanges", at = @At("MIXINEXTRAS:EXPRESSION"))
	void sendChanges_handleMinecartPosRot(
		ServerEntity instance, NewMinecartBehavior newMinecartBehavior, byte yRotn, byte xRotn, boolean shouldSendRotation,
		@Share("wRotn") LocalByteRef wRotn,
		@Share("vRotn") LocalByteRef vRotn
	) {
		this.handleMinecartPosRot(newMinecartBehavior, yRotn, xRotn, wRotn.get(), vRotn.get(), shouldSendRotation);
	}
	@Redirect(method = "sendChanges", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerEntity;createMovePacket(Lnet/minecraft/world/entity/PositionPath;BBZZ)Lnet/minecraft/network/protocol/game/MovementPacket;"
	))
	MovementPacket<ClientGamePacketListener> sendChanges_createMovePacket(
		ServerEntity instance, PositionPath position, byte yRotn, byte xRotn, boolean shouldSendPosition, boolean shouldSendRotation,
		@Share("wRotn") LocalByteRef wRotn,
		@Share("vRotn") LocalByteRef vRotn
	) {
		return this.createMovePacket(position, yRotn, xRotn, wRotn.get(), vRotn.get(), shouldSendPosition, shouldSendRotation);
	}
	@Inject(method = "sendChanges", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/server/level/ServerEntity;lastSentXRot:B",
		opcode = Opcodes.PUTFIELD
	))
	void sendChanges_lastSentWRot(CallbackInfo ci,
		@Share("wRotn") LocalByteRef wRotn,
		@Share("vRotn") LocalByteRef vRotn
	) {
		this.lastSentWRot = wRotn.get();
		this.lastSentVRot = vRotn.get();
	}
	@Inject(method = "sendChanges", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/network/protocol/game/ClientboundEntityPositionSyncPacket;yHeadRot()F"
	))
	void sendChanges_lastSentWHeadRotOnPositionSync(CallbackInfo ci, @Local(name = "positionSyncPacket") ClientboundEntityPositionSyncPacket positionSyncPacket) {
		this.lastSentWHeadRot = Mth.packDegrees(ClientboundEntityPositionSyncPacket4.as(positionSyncPacket).wHeadRot());
	}
	@Definition(id = "abs", method = "Ljava/lang/Math;abs(I)I")
	@Definition(id = "lastSentYHeadRot", field = "Lnet/minecraft/server/level/ServerEntity;lastSentYHeadRot:B")
	@Expression("abs(? - this.lastSentYHeadRot) >= 1")
	@ModifyExpressionValue(method = "sendChanges", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean sendChanges_lastSentWHeadRotOnSend(boolean original, @Share("wHeadRot") LocalByteRef wHeadRot) {
		wHeadRot.set(Mth.packDegrees(((Entity4) this.entity).getWHeadRot()));
		return original || Math.abs(wHeadRot.get() - this.lastSentWHeadRot) >= 1;
	}
	@ModifyExpressionValue(method = "sendChanges", at = @At(
		value = "NEW",
		target = "(Lnet/minecraft/world/entity/Entity;B)Lnet/minecraft/network/protocol/game/ClientboundRotateHeadPacket;"
	))
	ClientboundRotateHeadPacket sendChanges_ClientboundRotateHeadPacket(ClientboundRotateHeadPacket packet, @Share("wHeadRot") LocalByteRef wHeadRot) {
		((ClientboundRotateHeadPacket4) packet).setWHeadRotPacked(wHeadRot.get());
		this.lastSentWHeadRot = wHeadRot.get();
		return packet;
	}

	@Overwrite
	@Deprecated
	private @Nullable MovementPacket<ClientGamePacketListener> createMovePacket(
		PositionPath position, byte yRotn, byte xRotn, boolean shouldSendPosition, boolean shouldSendRotation
	) {
		throw Err4.rotation(null);
	}
	@Unique
	private @Nullable MovementPacket<ClientGamePacketListener> createMovePacket(
		PositionPath position, byte yRotn, byte xRotn, byte wRotn, byte vRotn, boolean shouldSendPosition, boolean shouldSendRotation
	) {
		if (this.entity.getRequiresPrecisePosition() || this.teleportDelay > FORCED_TELEPORT_PERIOD || this.wasRiding || this.wasOnGround != this.entity.onGround()) {
			this.wasOnGround = this.entity.onGround();
			this.teleportDelay = 0;
			return ClientboundEntityPositionSyncPacket.of(this.entity, position);
		}

		if (shouldSendPosition) {
			VecDelta encodedDelta = this.positionCodec.tryEncode(position);
			//noinspection ConstantValue
			if (encodedDelta == null || this.isFullPrecisionEncodingRequired(position.endPosition(), encodedDelta)) {
				return ClientboundEntityPositionSyncPacket.of(this.entity, position);
			} else {
				return shouldSendRotation
					? ClientboundMoveEntityPacket4.PosRot.of(this.entity.getId(), encodedDelta, yRotn, xRotn, wRotn, vRotn, this.entity.onGround())
					: new ClientboundMoveEntityPacket.Pos(this.entity.getId(), encodedDelta, this.entity.onGround());
			}
		} else {
			return shouldSendRotation ? ClientboundMoveEntityPacket4.Rot.of(this.entity.getId(), yRotn, xRotn, wRotn, vRotn, this.entity.onGround()) : null;
		}
	}

	@ModifyReturnValue(method = "isFullPrecisionEncodingRequired", at = @At("TAIL"))
	boolean isFullPrecisionEncodingRequired(
		boolean original,
		@Local(argsOnly = true, name = "pos") Vec3 pos,
		@Local(argsOnly = true, name = "delta") VecDelta delta
	) {
		if (this.entity instanceof ItemEntity) {
			final boolean hasDeltaW = VecDelta4.as(delta).hasDeltaW();
			final boolean losesW = VecDeltaCodec.encodingPrecisionLoss(((Vec4) pos).w) != 0.0;
			if (this.entity.verticalCollision && hasDeltaW && losesW) {
				return true;
			}
			if (this.entity.horizontalCollision && (
				delta.hasDeltaX() && losesW
					|| delta.hasDeltaZ() && losesW
					|| hasDeltaW && VecDeltaCodec.encodingPrecisionLoss(pos.x) != 0.0
					|| hasDeltaW && VecDeltaCodec.encodingPrecisionLoss(pos.z) != 0.0
			)) {
				return true;
			}
		}
		return original;
	}

	@Overwrite
	@Deprecated
	private void handleMinecartPosRot(NewMinecartBehavior newMinecartBehavior, byte yRotn, byte xRotn, boolean shouldSendRotation) {
		throw Err4.rotation(null);
	}
	@Unique
	private void handleMinecartPosRot(NewMinecartBehavior newMinecartBehavior, byte yRotn, byte xRotn, byte wRotn, byte vRotn, boolean shouldSendRotation) {
		this.sendDirtyEntityData();
		if (newMinecartBehavior.lerpSteps.isEmpty()) {
			Vec3 movement = this.entity.getDeltaMovement();
			double diff = movement.distanceToSqr(this.lastSentMovement);
			Vec3 currentPosition = this.entity.trackingPosition();
			boolean positionChanged = this.positionCodec.delta(currentPosition).lengthSqr() >= TOLERANCE_LEVEL_POSITION;
			boolean shouldSendPosition = positionChanged || this.tickCount % FORCED_POS_UPDATE_PERIOD == 0;
			if (shouldSendPosition || shouldSendRotation || diff > AABB4.EPSILON) {
				Entity4 entity4 = (Entity4) this.entity;
				this.synchronizer
					.sendToTrackingPlayers(
						new ClientboundMoveMinecartPacket(
							this.entity.getId(),
							List.of(
								NewMinecartBehavior4.MinecartStep.from(
									this.entity.position(), this.entity.getDeltaMovement(),
									this.entity.getYRot(), this.entity.getXRot(), entity4.getWRot(), entity4.getVRot(),
									1.0F
								)
							)
						)
					);
			}
		} else {
			this.synchronizer.sendToTrackingPlayers(new ClientboundMoveMinecartPacket(this.entity.getId(), List.copyOf(newMinecartBehavior.lerpSteps)));
			newMinecartBehavior.lerpSteps.clear();
		}

		this.lastSentYRot = yRotn;
		this.lastSentXRot = xRotn;
		this.lastSentWRot = wRotn;
		this.lastSentVRot = vRotn;
		this.positionCodec.setBase(this.entity.position());
	}

	@Override
	public float getLastSentWRot() {
		return Mth.unpackDegrees(this.lastSentWRot);
	}
	@Override
	public float getLastSentVRot() {
		return Mth.unpackDegrees(this.lastSentVRot);
	}
	@Override
	public float getLastSentWHeadRot() {
		return Mth.unpackDegrees(this.lastSentWHeadRot);
	}
}
