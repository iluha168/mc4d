package com.iluha168.mc4d.mixin.net.minecraft.client.particle;

import com.iluha168.mc4d.api.net.minecraft.client.particle.ItemPickupParticleGroup4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.particle.ItemPickupParticleGroup;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemPickupParticleGroup.class)
class ItemPickupParticleGroupMixin implements ItemPickupParticleGroup4 {
	@Mixin(ItemPickupParticleGroup.ParticleInstance.class)
	static class ParticleInstanceMixin implements ItemPickupParticleGroup4.ParticleInstance {
		@Unique
		private double wOffset;

		@Override
		public double wOffset() {
			return this.wOffset;
		}

		@Redirect(method = "fromParticle", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(DDD)D"
		))
		private static double fromParticle_distanceToSqr(
			Vec3 pos, double xx, double yy, double zz,
			@Local(argsOnly = true, name = "particle") ItemPickupParticle particle,
			@Local(argsOnly = true, name = "partialTickTime") float partialTickTime,
			@Local(name = "state") EntityRenderState state,
			@Local(name = "time") float time
		) {
			final double wt = Mth.lerp(partialTickTime, particle.targetWOld(), particle.targetW());
			final double ww = Mth.lerp(time, particle.w(), wt);
			state.setW(ww);
			return ((Vec4) pos).distanceToSqr(xx, yy, zz, ww);
		}
		@ModifyExpressionValue(method = "fromParticle", at = @At(
			value = "NEW",
			target = "(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;DDD)Lnet/minecraft/client/particle/ItemPickupParticleGroup$ParticleInstance;"
		))
		private static ItemPickupParticleGroup.ParticleInstance fromParticle_wOffset(
			ItemPickupParticleGroup.ParticleInstance original,
			@Local(name = "state") EntityRenderState state,
			@Local(name = "pos") Vec3 pos
		) {
			((ParticleInstanceMixin) (Object) original).wOffset = state.w() - ((Vec4) pos).w;
			return original;
		}
	}

	@Mixin(targets = "net.minecraft.client.particle.ItemPickupParticleGroup$State")
	static class StateMixin {
		@Redirect(method = "submit", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"
		))
		<S extends EntityRenderState> void submit(
			EntityRenderDispatcher entityRenderDispatcher, S renderState, CameraRenderState camera, double x, double y, double z, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
			@Local(name = "instance") ItemPickupParticleGroup.ParticleInstance instance
		) {
			entityRenderDispatcher.submit(renderState, camera, x, y, z, instance.wOffset(), poseStack, submitNodeCollector);
		}
	}
}
