package com.iluha168.mc4d.util.client;

import com.iluha168.mc4d.MC4DClient;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/**
 * Domain logic for w-range models rendering. Determines when section meshes need to be recompiled due to factors like:
 * - Toggling F3+F6 options
 * - Crossing a block grid boundary
 * - Crossing a w-range block model boundary
 * As well as time throttling to not nuke FPS.
 */
public final class RenderRangeW {
	/** The minimum time between re-meshes of a section that only update its ghost blocks. */
	public static final int REFRESH_GHOST_BLOCKS_EVERY_MS = 6;

	public final double cameraW;

	/** Whether {@link MC4DClient#NEIGHBOURING_SLICE_BLOCK_RENDERER} is enabled. */
	public final boolean neighbouringSliceRenderer = Minecraft.getInstance().debugEntries.isCurrentlyEnabled(MC4DClient.NEIGHBOURING_SLICE_BLOCK_RENDERER);

	/** Last extraction time. EXTRACTION, not "last compiled". */
	public final long extractedAtMs = Util.getMillis();

	// These are narrowed (written) by the compiling thread, read by the extracting one.
	private volatile double validFromW;
	private volatile double validUntilW;
	@SuppressWarnings("NonAtomicOperationOnVolatileField") // Only the thread compiling the section writes these.
	public void narrow(double fromW, double untilW) {
		this.validFromW = Math.max(this.validFromW, fromW);
		this.validUntilW = Math.min(this.validUntilW, untilW);
	}

	/** Extraction happens here. */
	public RenderRangeW(double cameraW) {
		this.cameraW = cameraW;
		this.validFromW = this.blockW();
		this.validUntilW = this.validFromW + 1; // W-range models cannot be wider than 1 block, so this is a safe initial cap.
	}

	public int blockW() {
		return Mth.floor(this.cameraW);
	}

	public boolean shouldRemesh(RenderRangeW current) {
		return current.cameraW < this.validFromW || current.cameraW >= this.validUntilW // Moved.
			|| current.neighbouringSliceRenderer != this.neighbouringSliceRenderer // Toggled the option.
			|| current.neighbouringSliceRenderer // Debug render should update always, but
				&& current.cameraW != this.cameraW // not if standing still of course
				&& current.extractedAtMs - this.extractedAtMs >= REFRESH_GHOST_BLOCKS_EVERY_MS; // and it is also throttled.
	}

	private double distanceToMiddle() {
		return Mth.frac(this.cameraW) - 0.5;
	}

	/** W offset to the closest other block slice. */
	public int neighbourDeltaW() {
		return this.distanceToMiddle() > 0 ? 1 : -1;
	}

	public float ghostBlockShrinkFactor() {
		return Math.abs((float) this.distanceToMiddle()) * 2.0F;
	}
	public int ghostBlockTintColor() {
		return ARGB.color(
			1.0F - this.ghostBlockShrinkFactor(), // Makes blocks that are closer less tinted
			ARGB.transparent(this.distanceToMiddle() > 0 ? MC4DClient.COLOR_ANA : MC4DClient.COLOR_KATA)
		);
	}
}
