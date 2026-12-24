package com.iluha168.mc4d.mixin.net.minecraft.world.level.blockscan;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelReader4;
import com.iluha168.mc4d.api.net.minecraft.world.level.blockscan.FilteredSectionCache4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.LevelChunkSection4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.blockscan.FilteredSectionCache;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Predicate;

@Mixin(FilteredSectionCache.class)
class FilteredSectionCacheMixin implements FilteredSectionCache4 {
	@Shadow
	@Final
	private LevelReader level;
	@Shadow
	@Final
	private FilteredSectionCache.@Nullable CacheEntry[] sectionCache;
	@Shadow
	@Final
	private Predicate<BlockState> statePredicate;

	@ModifyConstant(method = "<init>(Lnet/minecraft/world/level/LevelReader;Ljava/util/function/Predicate;Ljava/util/function/BiPredicate;)V", constant = @Constant(intValue = 8))
	private static int init(int size) {
		return size << 1;
	}

	@Redirect(method = "getBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/blockscan/FilteredSectionCache;getOrLoad(III)Lnet/minecraft/world/level/chunk/LevelChunkSection;"
	))
	@Nullable LevelChunkSection getBlockState_getOrLoad(
		FilteredSectionCache instance, int sectionX, int sectionY, int sectionZ,
		@Local(argsOnly = true, name = "pos") BlockPos pos
	) {
		final int sectionW = SectionPos.blockToSectionCoord(Vec4i.getW(pos));
		return this.getOrLoad(sectionX, sectionY, sectionZ, sectionW);
	}
	@Redirect(method = "getBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;getBlockState(III)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState getBlockState(
		LevelChunkSection section, int sectionX, int sectionY, int sectionZ,
		@Local(argsOnly = true, name = "pos") BlockPos pos
	) {
		final int relativeW = SectionPos.sectionRelative(Vec4i.getW(pos));
		return ((LevelChunkSection4) section).getBlockState(sectionX, sectionY, sectionZ, relativeW);
	}

	@Overwrite
	@Deprecated
	private @Nullable LevelChunkSection getOrLoad(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private @Nullable LevelChunkSection getOrLoad(int sectionX, int sectionY, int sectionZ, int sectionW) {
		final int hash = this.getHash(sectionX, sectionY, sectionZ, sectionW);
		FilteredSectionCache.CacheEntry cacheEntry = this.sectionCache[hash];
		if (cacheEntry == null || cacheEntry.sectionX() != sectionX || cacheEntry.sectionY() != sectionY || cacheEntry.sectionZ() != sectionZ || FilteredSectionCache4.CacheEntry.as(cacheEntry).sectionW() != sectionW) {
			final ChunkAccess chunk = ((LevelReader4) this.level).getChunk(sectionX, sectionZ, sectionW);
			final LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sectionY));
			cacheEntry = FilteredSectionCache4.CacheEntry.of(section.maybeHas(this.statePredicate) ? section : null, sectionX, sectionY, sectionZ, sectionW);
			this.sectionCache[hash] = cacheEntry;
		}

		return cacheEntry.chunkSection();
	}

	@Overwrite
	@Deprecated
	private int getHash(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private int getHash(int sectionX, int sectionY, int sectionZ, int sectionW) {
		return (sectionW & 1) << 3 | (sectionZ & 1) << 2 | (sectionY & 1) << 1 | sectionX & 1;
	}


	@Mixin(FilteredSectionCache.CacheEntry.class)
	static class CacheEntryMixin implements FilteredSectionCache4.CacheEntry {
		@Unique
		private int sectionW;
		@Unique
		private boolean sectionWNotSet = true;

		@Override
		public int sectionW() {
			if (this.sectionWNotSet) throw Err4.field4missing("sectionW");
			return this.sectionW;
		}
		@Override
		public void setSectionW(int sectionW) {
			this.sectionW = sectionW;
			this.sectionWNotSet = false;
		}

		// TODO toString
		// TODO hashCode
		// TODO equals
	}
}
