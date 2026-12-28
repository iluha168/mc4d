package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.chunk;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.chunk.RenderSectionRegion4;
import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.util.client.RenderRangeW;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.quad.MutableQuad;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SectionCompiler.class)
class SectionCompilerMixin {
	@Shadow @Final private BlockColors blockColors;

	@ModifyExpressionValue(method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;origin()Lnet/minecraft/core/BlockPos;"
	))
	private BlockPos compile_origin(BlockPos origin, @Local(argsOnly = true, name = "region") RenderSectionRegion region) {
		// Makes vanilla cover -1 slice over too.
		return ((BlockPos4) origin).offset(0, 0, 0, SectionPos.sectionRelative(((RenderSectionRegion4) region).renderRangeW().blockW()) - 1);
	}
	@SuppressWarnings({"MixinAnnotationTarget", "UnresolvedMixinReference"}) // Mixin after coremod
	@ModifyArg(method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;", index = 3, at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(IIII)Lnet/minecraft/core/BlockPos;"
	))
	private int compile_offset(int w) {
		// Makes vanilla cover +1 slice over too.
		return 2;
	}
	@WrapOperation(method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	private BlockState compile_peek(RenderSectionRegion region, BlockPos pos, Operation<BlockState> original, @Share("peeking") LocalBooleanRef peeking) {
		final BlockState state = original.call(region, pos);
		final RenderRangeW renderRangeW = ((RenderSectionRegion4) region).renderRangeW();
		if (Vec4i.getW(pos) != renderRangeW.blockW()) {
			// The vanilla loop covers slices outside the camera, we filter those out.
			peeking.set(false);
			return state.is(Blocks.MOVING_PISTON)
				? state // Unless they are blocks moving into/out of the slice, just the block entity had already, then they are partially overlapping and may render.
				: Blocks.AIR.defaultBlockState();
		}
		// If the current slice's block is invisible, show the next closest slice.
		if (renderRangeW.neighbouringSliceRenderer && state.isAir()) {
			//noinspection MixinExtrasOperationParameters - IDE false positive, wtf?
			final BlockState neighbour = original.call(region, ((BlockPos4) pos).offset(0, 0, 0, renderRangeW.neighbourDeltaW()));
			if (!neighbour.isAir()) {
				peeking.set(true);
				return neighbour;
			}
		}
		peeking.set(false);
		return state;
	}
	@WrapOperation(method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;tesselateBlock(Lnet/minecraft/client/renderer/block/BlockQuadOutput;FFFLnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;J)V"
	))
	private void compile_tesselateBlock(
		ModelBlockRenderer blockRenderer, BlockQuadOutput output, float x, float y, float z, BlockAndTintGetter level, BlockPos pos, BlockState blockState, BlockStateModel model, long seed, Operation<Void> original,
		@Local(argsOnly = true, name = "region") RenderSectionRegion region,
		@Share("peeking") LocalBooleanRef peeking,
		@Share("previewRenderer") LocalRef<ModelBlockRenderer> previewRenderer
	) {
		if (!peeking.get()) {
			original.call(blockRenderer, output, x, y, z, level, pos, blockState, model, seed);
			return;
		}
		if (previewRenderer.get() == null)
			previewRenderer.set(new ModelBlockRenderer(false, false, this.blockColors));
		final RenderRangeW renderRangeW = ((RenderSectionRegion4) region).renderRangeW();
		final float shrinkFactor = renderRangeW.ghostBlockShrinkFactor();
		final int tintColor = renderRangeW.ghostBlockTintColor();
		pos = ((BlockPos4) pos).offset(0, 0, 0, renderRangeW.neighbourDeltaW());
		final MutableQuad ghostQuad = new MutableQuad();
		original.call(
			previewRenderer.get(),
			(BlockQuadOutput) (quadX, quadY, quadZ, quad, instance) -> {
				instance.setLightCoords(LightCoordsUtil.FULL_SKY);
				instance.setColor(ARGB.alphaBlend(ARGB.scaleRGB(instance.getColor(), instance.getBrightness(0)), tintColor));
				instance.setBrightness((short) 255);
				ghostQuad.setFrom(quad);
				for (int vertex = 0; vertex < 4; vertex++) {
					ghostQuad.setPosition(vertex, FaceBakery.BLOCK_MIDDLE.lerp(quad.position(vertex), shrinkFactor, new Vector3f()));
				}
				output.put(quadX, quadY, quadZ, ghostQuad.toBakedQuad(), instance);
			},
			x, y, z, level, pos, blockState, model, blockState.getSeed(pos)
		);
	}
}
