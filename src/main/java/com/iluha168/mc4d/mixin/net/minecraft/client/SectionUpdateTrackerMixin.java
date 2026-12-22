package com.iluha168.mc4d.mixin.net.minecraft.client;

import com.iluha168.mc4d.api.net.minecraft.client.RotatingSectionStorage4;
import com.iluha168.mc4d.api.net.minecraft.client.SectionUpdateTracker4;
import com.iluha168.mc4d.api.net.minecraft.core.SectionPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelReader4;
import com.iluha168.mc4d.util.Err4;
import com.iluha168.mc4d.util.client.RenderRangeW;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.RotatingSectionStorage;
import net.minecraft.client.SectionUpdateTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SectionUpdateTracker.class)
class SectionUpdateTrackerMixin implements SectionUpdateTracker4 {
	@Shadow
	@Final
	private RotatingSectionStorage<SectionUpdateTracker.SectionDirtyState> storage;

	@Overwrite
	@Deprecated
	public void setDirty(int sectionX, int sectionY, int sectionZ, boolean playerChanged) {
		throw Err4.arguments3("SectionUpdateTracker4#setDirty");
	}
	@SuppressWarnings("unchecked")
	@Override
	public void setDirty(int sectionX, int sectionY, int sectionZ, int sectionW, boolean playerChanged) {
		final SectionUpdateTracker.SectionDirtyState section = ((RotatingSectionStorage4<SectionUpdateTracker.SectionDirtyState>) this.storage)
			.getValue(sectionX, sectionY, sectionZ, sectionW);
		if (section != null) {
			section.setDirty(playerChanged);
		}
	}

	@Redirect(method = "hasAllNeighbors", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;offset(JIII)J"
	))
	long hasAllNeighbors(long sectionNode, int stepX, int stepY, int stepZ) {
		// TODO hasAllNeighbors add W offsets when 4D renderer
		return SectionPos4.offset(sectionNode, stepX, stepY, stepZ, 0);
	}

	@Redirect(method = "doesChunkExistAt", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/multiplayer/ClientLevel;getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"
	))
	ChunkAccess doesChunkExistAt(ClientLevel level, int x, int z, ChunkStatus chunkStatus, boolean loadOrGenerate, @Local(argsOnly = true, name = "sectionNode") long sectionNode) {
		return ((LevelReader4) level).getChunk(x, z, SectionPos4.w(sectionNode), chunkStatus, loadOrGenerate);
	}

	@Mixin(SectionUpdateTracker.SectionDirtyState.class)
	static class SectionDirtyStateMixin implements SectionUpdateTracker4.SectionDirtyState {
		@Unique private @Nullable RenderRangeW renderRangeW;

		@Override
		public @Nullable RenderRangeW renderRangeW() {
			return this.renderRangeW;
		}
		@Override
		public void setRenderRangeW(@Nullable RenderRangeW renderRangeW) {
			this.renderRangeW = renderRangeW;
		}
	}
}
