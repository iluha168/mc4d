package com.iluha168.mc4d.api.net.minecraft.client.multiplayer;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.BlockAndTintGetter4;
import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link net.minecraft.client.multiplayer.ClientLevel}.
 */
public interface ClientLevel4 extends Level4, BlockAndTintGetter4 {
	default void animateTick(int xt, int yt, int zt, int wt) { throw Err4.unimplemented(); }
	default void doAnimateTick(int xt, int yt, int zt, int wt, int r, RandomSource animateRandom, @Nullable Block markerParticleTarget, BlockPos.MutableBlockPos pos) { throw Err4.unimplemented(); }

	default void setSectionDirtyWithNeighbors(int chunkX, int chunkY, int chunkZ, int chunkW) { throw Err4.unimplemented(); }
	default void setSectionRangeDirty(
		int minSectionX, int minSectionY, int minSectionZ, int minSectionW,
		int maxSectionX, int maxSectionY, int maxSectionZ, int maxSectionW
	) { throw Err4.unimplemented(); }
}
