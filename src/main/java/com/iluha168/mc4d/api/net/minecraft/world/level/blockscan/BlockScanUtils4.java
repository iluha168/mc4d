package com.iluha168.mc4d.api.net.minecraft.world.level.blockscan;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelReader4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.LevelChunkSection4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.blockscan.BlockMatcher;
import net.minecraft.world.level.blockscan.BlockStateConsumer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

/**
 * Implemented by {@link net.minecraft.world.level.blockscan.BlockScanUtils}.
 */
public interface BlockScanUtils4 {
	static boolean sectionBasedScan(
		LevelReader level,
		int minX, int minY, int minZ, int minW,
		int maxX, int maxY, int maxZ, int maxW,
		Predicate<BlockState> predicate, BiPredicate<BlockState, BlockPos> positionPredicate, BlockStateConsumer consumer
	) {
		final LevelReader4 level4 = (LevelReader4) level;
		final int minSectionX = SectionPos.blockToSectionCoord(minX);
		final int minSectionY = Math.max(level.getMinSectionY(), SectionPos.blockToSectionCoord(minY));
		final int minSectionZ = SectionPos.blockToSectionCoord(minZ);
		final int minSectionW = SectionPos.blockToSectionCoord(minW);
		final int maxSectionX = SectionPos.blockToSectionCoord(maxX);
		final int maxSectionY = Math.min(level.getMaxSectionY(), SectionPos.blockToSectionCoord(maxY));
		final int maxSectionZ = SectionPos.blockToSectionCoord(maxZ);
		final int maxSectionW = SectionPos.blockToSectionCoord(maxW);

		for (int x = minSectionX; x <= maxSectionX; x++) {
			for (int z = minSectionZ; z <= maxSectionZ; z++) {
				for (int w = minSectionW; w <= maxSectionW; w++) {
					final ChunkAccess chunk = level4.getChunk(x, z, w);

					for (int y = minSectionY; y <= maxSectionY; y++) {
						final LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(y));
						if (section.maybeHas(predicate)) {
							final int sectionOriginX = SectionPos.sectionToBlockCoord(x);
							final int sectionOriginY = SectionPos.sectionToBlockCoord(y);
							final int sectionOriginZ = SectionPos.sectionToBlockCoord(z);
							final int sectionOriginW = SectionPos.sectionToBlockCoord(w);
							final int fromX = SectionPos.sectionRelative(Math.max(sectionOriginX, minX));
							final int fromY = SectionPos.sectionRelative(Math.max(sectionOriginY, minY));
							final int fromZ = SectionPos.sectionRelative(Math.max(sectionOriginZ, minZ));
							final int fromW = SectionPos.sectionRelative(Math.max(sectionOriginW, minW));
							final int toX = SectionPos.sectionRelative(Math.min(SectionPos.sectionToBlockCoord(x, 15), maxX));
							final int toY = SectionPos.sectionRelative(Math.min(SectionPos.sectionToBlockCoord(y, 15), maxY));
							final int toZ = SectionPos.sectionRelative(Math.min(SectionPos.sectionToBlockCoord(z, 15), maxZ));
							final int toW = SectionPos.sectionRelative(Math.min(SectionPos.sectionToBlockCoord(w, 15), maxW));
							final BlockPos origin = BlockPos4.from(sectionOriginX, sectionOriginY, sectionOriginZ, sectionOriginW);
							// Neo: forward position-sensitive predicate
							if (findBlocksInSection(section, origin, fromX, fromY, fromZ, fromW, toX, toY, toZ, toW, predicate, positionPredicate, consumer)) {
								return true;
							}
						}
					}
				}
			}
		}

		boolean belowWorld = minY < level.getMinY();
		boolean aboveWorld = maxY > level.getMaxY();
		if ((belowWorld || aboveWorld) && predicate.test(Blocks.AIR.defaultBlockState())) {
			if (belowWorld) {
				for (BlockPos pos : BlockPos4.betweenClosed(minX, minY, minZ, minW, maxX, level.getMinY() - 1, maxZ, maxW)) {
					if (consumer.apply(pos, Blocks.AIR.defaultBlockState()).shouldAbort()) {
						return true;
					}
				}
			}

			if (aboveWorld) {
				for (BlockPos pos : BlockPos4.betweenClosed(minX, level.getMaxY() + 1, minZ, minW, maxX, maxY, maxZ, maxW)) {
					if (consumer.apply(pos, Blocks.AIR.defaultBlockState()).shouldAbort()) {
						return true;
					}
				}
			}
		}

		return false;
	}

	static boolean findBlocksInSection(
		LevelChunkSection section,
		BlockPos origin,
		int fromX, int fromY, int fromZ, int fromW,
		int toX, int toY, int toZ, int toW,
		Predicate<BlockState> predicate,
		BlockStateConsumer consumer
	) {
		return findBlocksInSection(section, origin, fromX, fromY, fromZ, fromW, toX, toY, toZ, toW, predicate, BlockMatcher.NO_POSITION_PREDICATE, consumer);
	}

	static boolean findBlocksInSection(
		LevelChunkSection section, BlockPos origin,
		int fromX, int fromY, int fromZ, int fromW,
		int toX, int toY, int toZ, int toW,
		Predicate<BlockState> predicate, BiPredicate<BlockState, BlockPos> positionPredicate, BlockStateConsumer consumer
	) {
		BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
		BlockPos4.MutableBlockPos mutablePos4 = (BlockPos4.MutableBlockPos) mutablePos;
		LevelChunkSection4 section4 = (LevelChunkSection4) section;

		for (int y = fromY; y <= toY; y++) {
			for (int w = fromW; w <= toW; w++) {
				for (int z = fromZ; z <= toZ; z++) {
					for (int x = fromX; x <= toX; x++) {
						BlockState blockState = section4.getBlockState(x, y, z, w);
						if (predicate.test(blockState)) {
							mutablePos4.setWithOffset(origin, x, y, z, w);
							// Neo: apply position-sensitive predicate
							if (positionPredicate.test(blockState, mutablePos) && consumer.apply(mutablePos, blockState).shouldAbort()) {
								return true;
							}
						}
					}
				}
			}
		}

		return false;
	}
}
