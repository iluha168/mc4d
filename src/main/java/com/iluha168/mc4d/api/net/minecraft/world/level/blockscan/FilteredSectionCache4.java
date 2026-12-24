package com.iluha168.mc4d.api.net.minecraft.world.level.blockscan;

import net.minecraft.world.level.blockscan.FilteredSectionCache;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link FilteredSectionCache}.
 */
public interface FilteredSectionCache4 {
	/**
	 * Implemented by {@link FilteredSectionCache.CacheEntry}.
	 */
	interface CacheEntry {
		static FilteredSectionCache4.CacheEntry as(FilteredSectionCache.CacheEntry entry) {
			return (FilteredSectionCache4.CacheEntry) (Object) entry;
		}

		static FilteredSectionCache.CacheEntry of(@Nullable LevelChunkSection chunkSection, int sectionX, int sectionY, int sectionZ, int sectionW) {
			final FilteredSectionCache.CacheEntry entry = new FilteredSectionCache.CacheEntry(chunkSection, sectionX, sectionY, sectionZ);
			as(entry).setSectionW(sectionW);
			return entry;
		}

		int sectionW();
		void setSectionW(int sectionW);
	}
}
