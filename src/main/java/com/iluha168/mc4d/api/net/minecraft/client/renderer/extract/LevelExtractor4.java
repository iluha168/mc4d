package com.iluha168.mc4d.api.net.minecraft.client.renderer.extract;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;

/**
 * Implemented by {@link net.minecraft.client.renderer.extract.LevelExtractor}.
 */
public interface LevelExtractor4 {
	default boolean isEntityVisible(Entity entity, Frustum frustum, double camX, double camY, double camZ, double camW, float partialTicks, long chunkFadeDuration) { throw Err4.unimplemented(); }

	default void setBlocksDirty(int x0, int y0, int z0, int w0, int x1, int y1, int z1, int w1) { throw Err4.unimplemented(); }

	default void setSectionDirtyWithNeighbors(int sectionX, int sectionY, int sectionZ, int sectionW) { throw Err4.unimplemented(); }
	default void setSectionRangeDirty(int minSectionX, int minSectionY, int minSectionZ, int minSectionW, int maxSectionX, int maxSectionY, int maxSectionZ, int maxSectionW) { throw Err4.unimplemented(); }
	default void setSectionDirty(int sectionX, int sectionY, int sectionZ, int sectionW) { throw Err4.unimplemented(); }
}
