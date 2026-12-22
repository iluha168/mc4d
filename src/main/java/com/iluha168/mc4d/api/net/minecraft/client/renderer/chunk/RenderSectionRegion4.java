package com.iluha168.mc4d.api.net.minecraft.client.renderer.chunk;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.BlockAndTintGetter4;
import com.iluha168.mc4d.util.client.RenderRangeW;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;

/**
 * Implemented by {@link RenderSectionRegion}.
 */
public interface RenderSectionRegion4 extends BlockAndTintGetter4 {
	int minSectionW();
	void setMinSectionW(int w);

	/** The slice the section is being compiled for. */
	RenderRangeW renderRangeW();
	void setRenderRangeW(RenderRangeW renderRangeW);
	@Override
	default double cameraW() {
		return this.renderRangeW().cameraW;
	}

	static int index(int minSectionX, int minSectionY, int minSectionZ, int minSectionW, int sectionX, int sectionY, int sectionZ, int sectionW) {
		int sz = RenderSectionRegion.SIZE;
		return (sectionX - minSectionX) + (sectionY - minSectionY) * sz + (sectionZ - minSectionZ) * sz * sz + (sectionW - minSectionW) * sz * sz * sz;
	}
}
