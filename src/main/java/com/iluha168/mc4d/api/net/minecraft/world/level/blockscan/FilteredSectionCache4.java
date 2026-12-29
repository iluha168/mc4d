package com.iluha168.mc4d.api.net.minecraft.world.level.blockscan;

import com.iluha168.mc4d.util.Err4;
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
		static FilteredSectionCache.CacheEntry of(@Nullable LevelChunkSection chunkSection, int sectionX, int sectionY, int sectionZ, int sectionW) {
			final FilteredSectionCache.CacheEntry entry = new FilteredSectionCache.CacheEntry(chunkSection, sectionX, sectionY, sectionZ);
			entry.setSectionW(sectionW);
			return entry;
		}

		default int sectionW() { throw Err4.unimplemented(); }
		default void setSectionW(int sectionW) { throw Err4.unimplemented(); }
	}
}
