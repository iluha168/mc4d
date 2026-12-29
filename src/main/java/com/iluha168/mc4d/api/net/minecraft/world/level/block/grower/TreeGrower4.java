package com.iluha168.mc4d.api.net.minecraft.world.level.block.grower;

import com.iluha168.mc4d.util.Err4;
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
		return List.of(
			Pair.of(level.getBlockState(pos.offset(dx       , 0, dz       , dw       )), pos.offset(dx       , 0, dz       , dw        )),
			Pair.of(level.getBlockState(pos.offset(dx + 1, 0, dz       , dw       )), pos.offset(dx + 1, 0, dz       , dw        )),
			Pair.of(level.getBlockState(pos.offset(dx,        0, dz + 1, dw       )), pos.offset(dx       , 0, dz + 1, dw        )),
			Pair.of(level.getBlockState(pos.offset(dx + 1, 0, dz + 1, dw       )), pos.offset(dx + 1, 0, dz + 1, dw        )),
			Pair.of(level.getBlockState(pos.offset(dx,        0, dz       , dw + 1)), pos.offset(dx       , 0, dz       , dw + 1)),
			Pair.of(level.getBlockState(pos.offset(dx + 1, 0, dz       , dw + 1)), pos.offset(dx + 1, 0, dz       , dw + 1)),
			Pair.of(level.getBlockState(pos.offset(dx,        0, dz + 1, dw + 1)), pos.offset(dx       , 0, dz + 1, dw + 1)),
			Pair.of(level.getBlockState(pos.offset(dx + 1, 0, dz + 1, dw + 1)), pos.offset(dx + 1, 0, dz + 1, dw + 1))
		);
	}

	/**
	 * Implemented by {@link TreeGrower.TwoByTwoSaplingPos}.
	 */
	interface TwoByTwoSaplingPos {
		default int offsetW() { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default void setOffsetW(int offsetW) { throw Err4.unimplemented(); }
	}
}
