package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.chunk;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.chunk.RenderSectionRegion4;
import com.iluha168.mc4d.util.Err4;
import com.iluha168.mc4d.util.client.RenderRangeW;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCopy;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSectionRegion.class)
class RenderSectionRegionMixin implements RenderSectionRegion4 {
	@Shadow
	@Final
	private int minSectionX;

	@Shadow
	@Final
	private int minSectionY;

	@Shadow
	@Final
	private int minSectionZ;

	@Shadow
	@Final
	private SectionCopy[] sections;

	@Unique
	private int minSectionW;
	@Unique
	private boolean minSectionWNotSet;
	@Unique
	private @Nullable RenderRangeW renderRangeW;

	@Override
	public int minSectionW() {
		if (this.minSectionWNotSet)
			throw Err4.field4missing("minSectionW");
		return this.minSectionW;
	}
	@Override
	public void setMinSectionW(int w) {
		this.minSectionW = w;
		this.minSectionWNotSet = false;
	}

	@Override
	public RenderRangeW renderRangeW() {
		if (this.renderRangeW == null)
			throw Err4.field4missing("renderRangeW");
		return this.renderRangeW;
	}
	@Override
	public void setRenderRangeW(@Nullable RenderRangeW renderRangeW) {
		this.renderRangeW = renderRangeW;
	}

	@Inject(
		method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;III[Lnet/minecraft/client/renderer/chunk/SectionCopy;Lit/unimi/dsi/fastutil/longs/Long2ObjectFunction;)V",
		at = @At("TAIL")
	)
	void init(CallbackInfo ci) {
		this.minSectionWNotSet = true;
	}

	@Overwrite
	@Deprecated
	private SectionCopy getSection(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private SectionCopy getSection(int sectionX, int sectionY, int sectionZ, int sectionW) {
		return this.sections[RenderSectionRegion4.index(this.minSectionX, this.minSectionY, this.minSectionZ, this.minSectionW, sectionX, sectionY, sectionZ, sectionW)];
	}

	@Overwrite
	@Deprecated
	public static int index(int minSectionX, int minSectionY, int minSectionZ, int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3("RenderSectionRegion4#index");
	}
}
