package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.entity.EntityType4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.RotationVec;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityType.class)
abstract
class EntityTypeMixin<T extends Entity> implements EntityType4<T> {
	@Shadow
	@Final
	private float spawnDimensionsScale;

	@Shadow
	public abstract float getWidth();

	@Shadow
	public abstract float getHeight();

	@Redirect(method = "create(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/PostSpawnProcessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/EntitySpawnReason;ZZ)Lnet/minecraft/world/entity/Entity;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;snapTo(DDDFF)V"
	))
	void create_snapTo(
		Entity entity, double x, double y, double z, float yRot, float xRot,
		@Local(argsOnly = true, name = "spawnPos") BlockPos spawnPos,
		@Local(argsOnly = true, name = "level") ServerLevel level
	) {
		entity.snapTo(x, y, z, spawnPos.getW() + 0.5, yRot, xRot, RotationVec.randomWRotDeg(level.getRandom()), xRot);
	}
	@Redirect(method = "create(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/PostSpawnProcessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/EntitySpawnReason;ZZ)Lnet/minecraft/world/entity/Entity;", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/entity/Mob;yHeadRot:F",
		opcode = Opcodes.PUTFIELD
	))
	void create_yHeadRot(Mob mob, float yHeadRot) {
		mob.setYHeadRot(yHeadRot, mob.getWRot());
	}
	@Redirect(method = "create(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/PostSpawnProcessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/EntitySpawnReason;ZZ)Lnet/minecraft/world/entity/Entity;", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/entity/Mob;yBodyRot:F",
		opcode = Opcodes.PUTFIELD
	))
	void create_yBodyRot(Mob mob, float yBodyRot) {
		mob.setYBodyRot(yBodyRot, mob.getWRot());
	}

	@Redirect(method = "getSpawnAABB(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/AABB;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/EntityType;getSpawnAABB(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	AABB getSpawnAABB(EntityType<?> instance, double x, double y, double z, @Local(argsOnly = true, name = "at") Vec3 at) {
		return this.getSpawnAABB(x, y, z, ((Vec4) at).w);
	}
	@Overwrite
	@Deprecated
	public AABB getSpawnAABB(double x, double y, double z) {
		throw Err4.arguments3("EntityType4#getSpawnAABB");
	}
	@Override
	public AABB4 getSpawnAABB(double x, double y, double z, double w) {
		final float halfWidth = this.spawnDimensionsScale * this.getWidth() / 2.0F;
		final float height = this.spawnDimensionsScale * this.getHeight();
		return new AABB4(
			x - halfWidth, y, z - halfWidth, w - halfWidth,
			x + halfWidth, y + height, z + halfWidth, w + halfWidth
		);
	}

	@Mixin(EntityType.Builder.class)
	static class BuilderMixin<T extends Entity> implements EntityType4.Builder<T> {
		@Shadow
		private EntityAttachments.Builder attachments;

		@Redirect(method = "passengerAttachments([F)Lnet/minecraft/world/entity/EntityType$Builder;", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/EntityAttachments$Builder;attach(Lnet/minecraft/world/entity/EntityAttachment;FFF)Lnet/minecraft/world/entity/EntityAttachments$Builder;"
		))
		EntityAttachments.Builder passengerAttachments(EntityAttachments.Builder attachments, EntityAttachment attachment, float x, float y, float z) {
			return attachments.attach(attachment, x, y, z, z);
		}

		@Overwrite
		@Deprecated
		public EntityType.Builder<T> attach(EntityAttachment attachment, float x, float y, float z) {
			//noinspection ConstantValue TODO reconsider when 4D renderer entity models
			if (true) {
				return this.attach(attachment, x, y, z, 0F);
			}
			throw Err4.arguments3("EntityType4.Builder#attach");
		}
		@Override
		public EntityType.Builder<T> attach(EntityAttachment attachment, float x, float y, float z, float w) {
			this.attachments = this.attachments.attach(attachment, x, y, z, w);
			//noinspection unchecked
			return (EntityType.Builder<T>) (Object) this;
		}
	}
}
