package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.entity;

import com.iluha168.mc4d.MC4DClient;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.entity.EntityRenderer4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> implements EntityRenderer4<T, S> {
	// TODO everything else

	@Shadow
	protected abstract boolean affectedByCulling(T entity);

	@Shadow
	protected abstract AABB getBoundingBoxForCulling(T entity, float partialTicks);

	@Shadow
	@Final
	protected EntityRenderDispatcher entityRenderDispatcher;

	@Redirect(method = "extractShadow", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;set(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	BlockPos.MutableBlockPos extractShadow(BlockPos.MutableBlockPos instance, int x, int y, int z, @Local(argsOnly = true, name = "state") S state) {
		// TODO extract a spherical shadow when 4D renderer
		return instance.set(x, y, z, Mth.floor(state.w()));
	}

	// TODO everything else

	@Overwrite
	@Deprecated
	public boolean shouldRender(T entity, Frustum culler, double camX, double camY, double camZ, float partialTicks) {
		throw Err4.arguments3("EntityRenderer4#shouldRender");
	}
	@Override
	public boolean shouldRender(T entity, Frustum culler, double camX, double camY, double camZ, double camW, float partialTicks) {
		if (!entity.shouldRender(camX, camY, camZ, camW)) {
			return false;
		}
		if (!this.affectedByCulling(entity)) {
			return true;
		}
		// TODO: return inflate(0.5) when 4D renderer
		final double dwMax = Minecraft.getInstance().debugEntries.isCurrentlyEnabled(MC4DClient.NEIGHBOURING_SLICE_ENTITY_RENDERER) ? 1 : 0;
		AABB boundingBox = ((AABB4) this.getBoundingBoxForCulling(entity, partialTicks)).inflate(0.5, 0.5, 0.5, dwMax);
		if (boundingBox.hasNaN() || boundingBox.getSize() == 0.0) {
			boundingBox = new AABB4(
				entity.getX() - 2.0,
				entity.getY() - 2.0,
				entity.getZ() - 2.0,
				entity.getW() - 2.0,
				entity.getX() + 2.0,
				entity.getY() + 2.0,
				entity.getZ() + 2.0,
				entity.getW() + 2.0
			);
		}

		if (culler.isVisible(boundingBox)) {
			return true;
		}
		if (entity instanceof Leashable leashable) {
			Entity leashHolder = leashable.getLeashHolder();
			if (leashHolder != null) {
				final AABB leasherBox = this.entityRenderDispatcher.getRenderer(leashHolder).getBoundingBoxForCulling4(leashHolder, partialTicks);
				return culler.isVisible(leasherBox) || culler.isVisible(boundingBox.minmax(leasherBox));
			}
		}

		return false;
	}

	@Override
	public AABB getBoundingBoxForCulling4(T entity, float partialTicks) {
		return this.getBoundingBoxForCulling(entity, partialTicks);
	}

	// TODO everything else

	@Definition(id = "z", field = "Lnet/minecraft/client/renderer/entity/state/EntityRenderState;z:D")
	@Expression("?.z = @(?)")
	@Inject(method = "extractRenderState", at = @At("MIXINEXTRAS:EXPRESSION"))
	void extractRenderState_w(T entity, S state, float partialTicks, CallbackInfo ci) {
		state.setW(Mth.lerp(partialTicks, entity.wOld(), entity.getW()));
	}
	@Redirect(method = "extractRenderState", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 extractRenderState_cart(
		double x, double y, double z,
		@Local(argsOnly = true, name = "partialTicks") float partialTicks,
		@Local(name = "minecart") AbstractMinecart minecart
	) {
		final double cartLerpW = Mth.lerp(partialTicks, minecart.wOld(), minecart.getW());
		return new Vec4(x, y, z, cartLerpW);
	}

	// TODO everything else
}
