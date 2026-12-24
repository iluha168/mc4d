package com.iluha168.mc4d.api.net.minecraft.world.level.block.grower;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

/**
 * Implemented by {@link TreeGrower}.
 */
public interface TreeGrower4 {
	static List<Pair<BlockState, BlockPos>> getSurroundingBlockStates(ServerLevel level, BlockPos pos, int dx, int dz, int dw) {
		final BlockPos4 pos4 = (BlockPos4) pos;
		return List.of(
			Pair.of(level.getBlockState(pos4.offset(dx       , 0, dz       , dw       )), pos4.offset(dx       , 0, dz       , dw        )),
			Pair.of(level.getBlockState(pos4.offset(dx + 1, 0, dz       , dw       )), pos4.offset(dx + 1, 0, dz       , dw        )),
			Pair.of(level.getBlockState(pos4.offset(dx,        0, dz + 1, dw       )), pos4.offset(dx       , 0, dz + 1, dw        )),
			Pair.of(level.getBlockState(pos4.offset(dx + 1, 0, dz + 1, dw       )), pos4.offset(dx + 1, 0, dz + 1, dw        )),
			Pair.of(level.getBlockState(pos4.offset(dx,        0, dz       , dw + 1)), pos4.offset(dx       , 0, dz       , dw + 1)),
			Pair.of(level.getBlockState(pos4.offset(dx + 1, 0, dz       , dw + 1)), pos4.offset(dx + 1, 0, dz       , dw + 1)),
			Pair.of(level.getBlockState(pos4.offset(dx,        0, dz + 1, dw + 1)), pos4.offset(dx       , 0, dz + 1, dw + 1)),
			Pair.of(level.getBlockState(pos4.offset(dx + 1, 0, dz + 1, dw + 1)), pos4.offset(dx + 1, 0, dz + 1, dw + 1))
		);
	}

	/**
	 * Implemented by {@link TreeGrower.TwoByTwoSaplingPos}.
	 */
	interface TwoByTwoSaplingPos {
		static TreeGrower4.TwoByTwoSaplingPos as(TreeGrower.TwoByTwoSaplingPos pos) {
			return (TreeGrower4.TwoByTwoSaplingPos) (Object) pos;
		}

		int offsetW();
		@ApiStatus.Internal
		void setOffsetW(int offsetW);
	}
}
