package com.iluha168.mc4d.api.net.minecraft;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import net.minecraft.CrashReportUtil;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelHeightAccessor;

import java.util.Locale;

/**
 * Implemented by {@link CrashReportUtil}.
 */
public interface CrashReportUtil4 {
	static String formatLocation(LevelHeightAccessor levelHeightAccessor, double x, double y, double z, double w) {
		return String.format(
			Locale.ROOT, "%.2f,%.2f,%.2f,%.2f - %s",
			x, y, z, w, CrashReportUtil.formatLocation(levelHeightAccessor, BlockPos4.containing(x, y, z, w))
		);
	}
	static String formatLocation(LevelHeightAccessor levelHeightAccessor, int x, int y, int z, int w) {
		final StringBuilder result = new StringBuilder();

		try {
			result.append(String.format(Locale.ROOT, "World: (%d,%d,%d,%d)", x, y, z, w));
		} catch (Throwable ignored) {
			result.append("(Error finding world loc)");
		}

		result.append(", ");

		try {
			final int sectionX = SectionPos.blockToSectionCoord(x);
			final int sectionY = SectionPos.blockToSectionCoord(y);
			final int sectionZ = SectionPos.blockToSectionCoord(z);
			final int sectionW = SectionPos.blockToSectionCoord(w);

			final int relativeX = SectionPos.sectionRelative(x);
			final int relativeY = SectionPos.sectionRelative(y);
			final int relativeZ = SectionPos.sectionRelative(z);
			final int relativeW = SectionPos.sectionRelative(w);

			final int minBlockX = SectionPos.sectionToBlockCoord(sectionX);
			final int minBlockY = levelHeightAccessor.getMinY();
			final int minBlockZ = SectionPos.sectionToBlockCoord(sectionZ);
			final int minBlockW = SectionPos.sectionToBlockCoord(sectionW);

			final int maxBlockX = SectionPos.sectionToBlockCoord(sectionX + 1) - 1;
			final int maxBlockY = levelHeightAccessor.getMaxY();
			final int maxBlockZ = SectionPos.sectionToBlockCoord(sectionZ + 1) - 1;
			final int maxBlockW = SectionPos.sectionToBlockCoord(sectionW + 1) - 1;

			result.append(
				String.format(
					Locale.ROOT,
					"Section: (at %d,%d,%d,%d in %d,%d,%d,%d; chunk contains blocks %d,%d,%d,%d to %d,%d,%d,%d)",
					relativeX, relativeY, relativeZ, relativeW,
					sectionX, sectionY, sectionZ, sectionW,
					minBlockX, minBlockY, minBlockZ, minBlockW,
					maxBlockX, maxBlockY, maxBlockZ, maxBlockW
				)
			);
		} catch (Throwable ignored) {
			result.append("(Error finding chunk loc)");
		}

		result.append(", ");

		try {
			final int regionX = x >> 9;
			final int regionZ = z >> 9;
			final int regionW = w >> 9;

			final int minChunkX = regionX << 5;
			final int minChunkZ = regionZ << 5;
			final int minChunkW = regionW << 5;

			final int maxChunkX = (regionX + 1 << 5) - 1;
			final int maxChunkZ = (regionZ + 1 << 5) - 1;
			final int maxChunkW = (regionW + 1 << 5) - 1;

			final int minBlockX = regionX << 9;
			final int minBlockY = levelHeightAccessor.getMinY();
			final int minBlockZ = regionZ << 9;
			final int minBlockW = regionW << 9;

			final int maxBlockX = (regionX + 1 << 9) - 1;
			final int maxBlockY = levelHeightAccessor.getMaxY();
			final int maxBlockZ = (regionZ + 1 << 9) - 1;
			final int maxBlockW = (regionW + 1 << 9) - 1;

			result.append(
				String.format(
					Locale.ROOT,
					"Region: (%d,%d,%d; contains chunks %d,%d,%d to %d,%d,%d, blocks %d,%d,%d,%d to %d,%d,%d,%d)",
					regionX, regionZ, regionW,
					minChunkX, minChunkZ, minChunkW,
					maxChunkX, maxChunkZ, maxChunkW,
					minBlockX, minBlockY, minBlockZ, minBlockW,
					maxBlockX, maxBlockY, maxBlockZ, maxBlockW
				)
			);
		} catch (Throwable ignored) {
			result.append("(Error finding world loc)");
		}

		return result.toString();
	}
}
