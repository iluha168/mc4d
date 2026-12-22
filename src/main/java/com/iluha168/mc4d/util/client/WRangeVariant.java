package com.iluha168.mc4d.util.client;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.BlockAndTintGetter4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.block.dispatch.Variant4;
import com.iluha168.mc4d.api.net.minecraft.client.renderer.chunk.RenderSectionRegion4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import it.unimi.dsi.fastutil.floats.FloatRBTreeSet;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * The 4D counterpart of {@link SingleVariant}.
 * Picks one of several 3D models based on the camera's block-local W position.
 */
public class WRangeVariant implements DynamicBlockStateModel {
	/** {@code parts[i]} is shown while the camera's block-local W is within [{@code edges[i]};{@code edges[i + 1]}). */
	private final BlockStateModelPart[] parts;
	/** block-local coordinates of boundaries between 3D models, the parts. */
	private final float[] edges;

	/**
	 * The "model" field of a blockstate variant definition.
	 * We fall back to it when a block is rendered outside its own slice (possible with debug renderer), or outside a level.
	 */
	private final BlockStateModelPart fallbackPart;
	@BakedQuad.MaterialFlags
	private final int materialFlags;

	/**
	 * Creates and bakes at the same time.
	 * @param slices may overlap, the first matching one wins.
	 */
	public WRangeVariant(ModelBaker modelBakery, Identifier fallbackModel, List<Variant4.WRangeModel> slices, ModelState modelState) {
		// Start with 0 and 16 in the set.
		final FloatRBTreeSet edgeSet = new FloatRBTreeSet(new float[]{0.0F, Variant4.W_SCALE});
		// For every 3D model, add its range to the set.
		for (final Variant4.WRangeModel slice : slices) {
			edgeSet.add(Math.clamp(slice.minW(), 0.0F, Variant4.W_SCALE));
			edgeSet.add(Math.clamp(slice.maxW(), 0.0F, Variant4.W_SCALE));
		}
		this.edges = edgeSet.toFloatArray();
		// Allocate space for models of every W slice defined by the edges.
		this.parts = new BlockStateModelPart[this.edges.length - 1];
		// The default, for W ranges not covered by the resource pack, we display missingno.
		Arrays.fill(this.parts, modelBakery.missingBlockModelPart());
		// Figure out which edge corresponds to which model.
		// Reversed, so that the 3D model closer to the top of the definition gets written last, and therefore, takes priority.
		for (final Variant4.WRangeModel slice : slices.reversed()) {
			final BlockStateModelPart part = SimpleModelWrapper.bake(modelBakery, slice.model(), modelState);
			for (int i = 0; i < this.parts.length; i++)
				if (slice.contains(this.edges[i])) // The check is inclusive, basically, "which model starts at this edge".
					this.parts[i] = part;
		}

		this.fallbackPart = SimpleModelWrapper.bake(modelBakery, fallbackModel, modelState);
		int materialFlags = this.fallbackPart.materialFlags();
		for (final BlockStateModelPart part : this.parts)
			materialFlags |= part.materialFlags();
		this.materialFlags = materialFlags;
	}

	private @NonNull BlockStateModelPart partAt(@NonNull BlockAndTintGetter level, @NonNull BlockPos pos) {
		final int blockW = Vec4i.getW(pos);
		// camera's W relative to block pos, scaled to [0;W_SCALE) per block.
		final double localW = (((BlockAndTintGetter4) level).cameraW() - blockW) * Variant4.W_SCALE;
		for (int i = 0; i < this.parts.length; i++)
			if (localW >= this.edges[i] && localW < this.edges[i + 1]) {
				if (level instanceof RenderSectionRegion4 region) {
					// During rendering, every block contributes to narrowing the render W range.
					// That is the range, in which the camera can move freely without needing a remesh.
					region.renderRangeW().narrow(
						blockW + (double) this.edges[i] / Variant4.W_SCALE,
						blockW + (double) this.edges[i + 1] / Variant4.W_SCALE
					);
				}
				return this.parts[i];
			}
		return this.fallbackPart;
	}

	@Override
	public Material.@NonNull Baked particleMaterial() {
		return this.fallbackPart.particleMaterial();
	}
	@Override
	public Material.@NonNull Baked particleMaterial(@NonNull BlockAndTintGetter level, @NonNull BlockPos pos, @Nullable BlockState state) {
		return this.partAt(level, pos).particleMaterial();
	}

	@BakedQuad.MaterialFlags
	@Override
	public int materialFlags() {
		return this.materialFlags;
	}
	@BakedQuad.MaterialFlags
	@Override
	public int materialFlags(@NonNull BlockAndTintGetter level, @NonNull BlockPos pos, @Nullable BlockState state) {
		return this.partAt(level, pos).materialFlags();
	}

	@Override
	public @NonNull Object createGeometryKey(@NonNull BlockAndTintGetter level, @NonNull BlockPos pos, @Nullable BlockState state, @Nullable RandomSource random) {
		return this.partAt(level, pos);
	}

	@Override
	public void collectParts(@NonNull BlockAndTintGetter level, @NonNull BlockPos pos, @Nullable BlockState state, @Nullable RandomSource random, @NonNull List<BlockStateModelPart> parts) {
		parts.add(this.partAt(level, pos));
	}
}
