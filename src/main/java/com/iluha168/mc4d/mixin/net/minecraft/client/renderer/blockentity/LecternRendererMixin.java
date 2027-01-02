package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.blockentity;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.client.renderer.blockentity.LecternRenderer;
import net.minecraft.client.renderer.blockentity.state.LecternRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LecternRenderer.class)
class LecternRendererMixin {
	/** Vanilla's tilt of the book. */
	@Unique
	private static final double TILT = Math.toRadians(67.5);

	@WrapOperation(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/LecternBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/LecternRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/Direction;toYRot()F"
	))
	float extractRenderState(Direction facing, Operation<Float> original, @Local(argsOnly = true, name = "state") LecternRenderState state) {
		state.setWRot(facing.toWRot());
		return original.call(facing);
	}

	@ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/LecternRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/client/renderer/blockentity/state/LecternRenderState;hasBook:Z",
		opcode = Opcodes.GETFIELD
	))
	boolean submit_hasBook(
		boolean hasBook,
		@Local(argsOnly = true, name = "state") LecternRenderState state,
		@Local(argsOnly = true, name = "camera") CameraRenderState camera,
		@Share("dwCamera") LocalDoubleRef dwCamera
	) {
		final double offsetW = ((Vec4) camera.pos).w - (state.blockPos.getW() + 0.5);
		if (state.wRot() == 0.0F) {
			dwCamera.set(0.0);
			// Do not render outside camera slice, pretend the lectern has no book.
			return hasBook && Math.abs(offsetW) <= 14.0/16.0/2.0; // The book spans 14px out of 16; divide by 2 to get abs offset.
		}
		dwCamera.set(-offsetW * Math.signum(state.wRot())); // Take the facing into account.

		// Do not render outside camera slice, but this time, the reason is vertical.
		// This branch runs only for ana-kata lecterns.

		// Dividing by the sine gives the distance along the book's height the camera slice is observing.
		// The height of the book is 10px when standing up (it is not in lecterns, hence the division), so outside the 10px range the book ends.
		// Vanilla also moves the book 0.125 down for some reason, which we also replay.
		return hasBook && Math.abs(dwCamera.get() / Math.sin(TILT) + 0.125) <= 10.0/16.0/2.0; // divide by 2 to get abs offset
	}
	@ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/LecternRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(
		value = "CONSTANT",
		args = "floatValue=1.0625F"
	))
	float submit_height(float y, @Share("dwCamera") LocalDoubleRef dwCamera) {
		return y + (float) (dwCamera.get() / Math.tan(TILT)); // Convert horizontal offset along w into the book's dy at that camera slice.
	}
	@ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/LecternRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(
		value = "CONSTANT",
		args = "floatValue=67.5F"
	))
	float submit_slope(float degrees, @Local(argsOnly = true, name = "state") LecternRenderState state) {
		return state.wRot() == 0.0F ? degrees : 90.0F; // Do not rotate the book for lecterns along w.
	}
	@ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/LecternRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(
		value = "CONSTANT",
		args = "floatValue=-0.125F"
	))
	float submit_shift(float shift, @Local(argsOnly = true, name = "state") LecternRenderState state) {
		return state.wRot() == 0.0F ? shift : 0.0F /* Lectern is facing along w */;
	}
}
