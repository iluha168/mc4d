package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.extract;

import com.iluha168.mc4d.api.net.minecraft.client.SectionUpdateTracker4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.chunk.RenderSectionRegion4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.culling.Frustum4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.entity.EntityRenderDispatcher4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.extract.LevelExtractor4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.state.level.BlockBreakingRenderState4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkSource4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.shapes.VoxelShape4;
import com.iluha168.mc4d.util.Err4;
import com.iluha168.mc4d.util.client.RenderRangeW;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.SectionUpdateTracker;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
class LevelExtractorMixin implements LevelExtractor4 {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	@Final
	private LevelRenderer levelRenderer;

	@Shadow
	private @Nullable ClientLevel level;

	@Shadow
	private @Nullable SectionUpdateTracker sectionUpdateTracker;

	@Redirect(method = "lambda$extract$0", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/multiplayer/ClientChunkCache;hasChunk(II)Z"
	))
	boolean extract_hasChunk(ClientChunkCache chunkCache, int x, int z, @Local(argsOnly = true, name = "expectedChunk") long expectedChunk) {
		return ((ChunkSource4) chunkCache).hasChunk(x, z, ChunkPos4.getW(expectedChunk));
	}
	@ModifyExpressionValue(method = "extract", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/SectionUpdateTracker$SectionDirtyState;isDirty()Z"
	)) // TODO remove when rewriting rendering to 4D
	boolean extract_isDirty(
		boolean isDirty,
		@Local(name = "dirtyState") SectionUpdateTracker.SectionDirtyState dirtyState,
		@Local(name = "cameraPos") Vec3 cameraPos
	) {
		final RenderRangeW extracted = ((SectionUpdateTracker4.SectionDirtyState) dirtyState).renderRangeW();
		return isDirty || extracted != null && extracted.shouldRemesh(new RenderRangeW(((Vec4) cameraPos).w));
	}
	@ModifyExpressionValue(method = "extract", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/chunk/RenderRegionCache;createRegion(Lnet/minecraft/client/multiplayer/ClientLevel;J)Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;"
	))
	RenderSectionRegion extract_createRegion(
		RenderSectionRegion region,
		@Local(name = "dirtyState") SectionUpdateTracker.SectionDirtyState dirtyState,
		@Local(name = "cameraPos") Vec3 cameraPos
	) {
		final RenderRangeW renderRangeW = new RenderRangeW(((Vec4) cameraPos).w);
		((RenderSectionRegion4) region).setRenderRangeW(renderRangeW);
		((SectionUpdateTracker4.SectionDirtyState) dirtyState).setRenderRangeW(renderRangeW);
		return region;
	}

	@Definition(id = "camZ", local = @Local(type = double.class, name = "camZ"))
	@Expression("camZ = @(?)")
	@Inject(method = "extractVisibleEntities", at = @At("MIXINEXTRAS:EXPRESSION"))
	void extractVisibleEntities(
		Camera camera, Frustum frustum, DeltaTracker deltaTracker, LevelRenderState output, CallbackInfo ci,
		@Share("camW") LocalDoubleRef camW, @Local(name = "cameraPos") Vec3 cameraPos
	) {
		camW.set(((Vec4) cameraPos).w);
	}
	@Redirect(method = "extractVisibleEntities", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;isEntityVisible(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDFJ)Z"
	))
	boolean extractVisibleEntities_isEntityVisible(
		LevelExtractor This, Entity entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks, long chunkFadeDuration,
		@Share("camW") LocalDoubleRef camW
	) {
		return this.isEntityVisible(entity, frustum, camX, camY, camZ, camW.get(), partialTicks, chunkFadeDuration);
	}
	@Definition(id = "zOld", field = "Lnet/minecraft/world/entity/Entity;zOld:D")
	@Definition(id = "entity", local = @Local(type = Entity.class, name = "entity"))
	@Definition(id = "getZ", method = "Lnet/minecraft/world/entity/Entity;getZ()D")
	@Expression("entity.zOld = entity.getZ()")
	@Inject(method = "extractVisibleEntities", at = @At("MIXINEXTRAS:EXPRESSION"))
	void extractVisibleEntities_setWOld(
		Camera camera, Frustum frustum, DeltaTracker deltaTracker, LevelRenderState output, CallbackInfo ci,
		@Local(name = "entity") Entity entity
	) {
		final Entity4 entity4 = (Entity4) entity;
		entity4.setWOld(entity4.getW());
	}

	@Overwrite
	@Deprecated
	public boolean isEntityVisible(Entity entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks, long chunkFadeDuration) {
		throw Err4.arguments3("LevelExtractor4#isEntityVisible");
	}
	@Override
	public boolean isEntityVisible(Entity entity, Frustum frustum, double camX, double camY, double camZ, double camW, float partialTicks, long chunkFadeDuration) {
		if (this.level == null) {
			return false;
		}
		if (((EntityRenderDispatcher4) this.levelRenderer.entityRenderDispatcher()).shouldRender(entity, frustum, camX, camY, camZ, camW, partialTicks)
			|| this.minecraft.player != null && entity.hasIndirectPassenger(this.minecraft.player)
		) {
			final BlockPos blockPos = entity.blockPosition();
			return this.level.isOutsideBuildHeight(blockPos.getY()) || this.levelRenderer.isSectionCompiledAndVisible(blockPos, chunkFadeDuration);
		}
		return false;
	}

	// TODO extractVisibleBlockEntities when 4D renderer

	@Redirect(method = "extractBlockDestroyAnimation", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;distToCenterSqr(DDD)D"
	))
	double extractBlockDestroyAnimation_distance(BlockPos instance, double x, double y, double z, @Local(name = "cameraPos") Vec3 cameraPos) {
		return instance.distToCenterSqr(cameraPos);
	}
	@Expression("? > 1024.0")
	@ModifyExpressionValue(method = "extractBlockDestroyAnimation", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean extractBlockDestroyAnimation_outsideSlice(
		boolean tooFar,
		@Local(name = "pos") BlockPos pos,
		@Local(name = "cameraPos") Vec3 cameraPos
	) {
		if (tooFar || this.level == null) return true;
		// TODO when 4D renderer distance to actual camera
		// Right now we just check for intersections with the camera slice.
		final VoxelShape shape = this.level.getBlockState(pos).getShape(this.level, pos);
		return ((VoxelShape4) shape).sliceW(((Vec4) cameraPos).w - Vec4i.getW(pos)).isEmpty();
	}
	@ModifyExpressionValue(method = "extractBlockDestroyAnimation", at = @At(
		value = "NEW",
		target = "(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ILnet/neoforged/neoforge/model/data/ModelData;)Lnet/minecraft/client/renderer/state/level/BlockBreakingRenderState;"
	))
	BlockBreakingRenderState extractBlockDestroyAnimation_cameraW(BlockBreakingRenderState state, @Local(name = "cameraPos") Vec3 cameraPos) {
		BlockBreakingRenderState4.as(state).setCameraW(((Vec4) cameraPos).w);
		return state;
	}

	@Redirect(method = "getViewBlockingStateAndPos", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;move(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB getViewBlockingStateAndPos(
		AABB nearPlaneBounds, double xa, double ya, double za,
		@Local(argsOnly = true, name = "frustum") Frustum frustum
	) {
		return ((AABB4) nearPlaneBounds).move(xa, ya, za, ((Frustum4) frustum).getCamW());
	}

	@Redirect(method = "setBlockDirty(Lnet/minecraft/core/BlockPos;Z)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;setSectionDirty(IIIZ)V"
	))
	void setBlockDirty(LevelExtractor This, int sectionX, int sectionY, int sectionZ, boolean playerChanged, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		final int blockW = Vec4i.getW(pos);
		for (int w = blockW - 1; w <= blockW + 1; w++)
			this.setSectionDirty(sectionX, sectionY, sectionZ, SectionPos.blockToSectionCoord(w), playerChanged);
	}

	@Overwrite
	@Deprecated
	public void setBlocksDirty(int x0, int y0, int z0, int x1, int y1, int z1) {
		throw Err4.arguments3("LevelExtractor4#setBlocksDirty");
	}
	@Override
	public void setBlocksDirty(int x0, int y0, int z0, int w0, int x1, int y1, int z1, int w1) {
		for (int w = w0 - 1; w <= w1 + 1; w++)
			for (int z = z0 - 1; z <= z1 + 1; z++)
				for (int x = x0 - 1; x <= x1 + 1; x++)
					for (int y = y0 - 1; y <= y1 + 1; y++)
						this.setSectionDirty(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(y), SectionPos.blockToSectionCoord(z), SectionPos.blockToSectionCoord(w));
	}

	@Redirect(method = "setBlockDirty(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;setBlocksDirty(IIIIII)V"
	))
	void setBlockDirty(LevelExtractor This, int x0, int y0, int z0, int x1, int y1, int z1, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		final int w = Vec4i.getW(pos);
		this.setBlocksDirty(x0, y0, z0, w, x1, y1, z1, w);
	}

	@Overwrite
	@Deprecated
	public void setSectionDirtyWithNeighbors(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3("LevelExtractor4#setSectionDirtyWithNeighbors");
	}
	@Override
	public void setSectionDirtyWithNeighbors(int sectionX, int sectionY, int sectionZ, int sectionW) {
		this.setSectionRangeDirty(sectionX - 1, sectionY - 1, sectionZ - 1, sectionW - 1, sectionX + 1, sectionY + 1, sectionZ + 1, sectionW + 1);
	}

	@Overwrite
	@Deprecated
	public void setSectionRangeDirty(int minSectionX, int minSectionY, int minSectionZ, int maxSectionX, int maxSectionY, int maxSectionZ) {
		throw Err4.arguments3("LevelExtractor4#setSectionRangeDirty");
	}
	@Override
	public void setSectionRangeDirty(int minSectionX, int minSectionY, int minSectionZ, int minSectionW, int maxSectionX, int maxSectionY, int maxSectionZ, int maxSectionW) {
		for (int w = minSectionW; w <= maxSectionW; w++)
			for (int z = minSectionZ; z <= maxSectionZ; z++)
				for (int x = minSectionX; x <= maxSectionX; x++)
					for (int y = minSectionY; y <= maxSectionY; y++)
						this.setSectionDirty(x, y, z, w);
	}

	@Overwrite
	@Deprecated
	public void setSectionDirty(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3("LevelExtractor4#setSectionDirty");
	}
	@Override
	public void setSectionDirty(int sectionX, int sectionY, int sectionZ, int sectionW) {
		this.setSectionDirty(sectionX, sectionY, sectionZ, sectionW, false);
	}

	@Overwrite
	@Deprecated
	private void setSectionDirty(int sectionX, int sectionY, int sectionZ, boolean playerChanged) {
		throw Err4.arguments3(null);
	}
	@Unique
	private void setSectionDirty(int sectionX, int sectionY, int sectionZ, int sectionW, boolean playerChanged) {
		//noinspection DataFlowIssue
		((SectionUpdateTracker4) this.sectionUpdateTracker).setDirty(sectionX, sectionY, sectionZ, sectionW, playerChanged);
	}
}
