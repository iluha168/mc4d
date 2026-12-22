package com.iluha168.mc4d.api.net.minecraft.client;

import com.iluha168.mc4d.util.client.RenderRangeW;
import net.minecraft.client.SectionUpdateTracker;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link SectionUpdateTracker}.
 */
public interface SectionUpdateTracker4 {
	void setDirty(int sectionX, int sectionY, int sectionZ, int sectionW, boolean playerChanged);

	/**
	 * Implemented by {@link SectionUpdateTracker.SectionDirtyState}.
	 */
	interface SectionDirtyState {
		/**
		 * Additional field to mark sections dirty when we cross boundaries of W-ranged models. Or entire blocks.
		 * Stores the slice this section was last extracted for, before it is even compiled. If we (camera) are out of this slice, remesh.
		 */
		@Nullable RenderRangeW renderRangeW();
		void setRenderRangeW(RenderRangeW renderRangeW);
	}
}
