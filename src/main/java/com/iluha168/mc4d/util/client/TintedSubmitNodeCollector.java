package com.iluha168.mc4d.util.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.quad.MutableQuad;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * Very tricky subclass that tints everything submitted to it.
 * But it is a subclass, so it gets its own copy of every final field:
 * after using this proxy, one must {@link #flushInto} a regular {@link SubmitNodeStorage}.
 */
public final class TintedSubmitNodeCollector extends SubmitNodeStorage {
	private final int tintColor;

	/**
	 * @param tintColor see {@link ARGB#alphaBlend}
	 * @param target the storage we are proxying, to later {@link #flushInto}.
	 */
	public TintedSubmitNodeCollector(int tintColor, SubmitNodeStorage target) {
		this.tintColor = tintColor;
		this.useImprovedTransparency = target.useImprovedTransparency;
	}

	@Override
	public @NonNull SubmitNodeCollection order(int order) {
		return this.getSubmitsPerOrder().computeIfAbsent(order, _ -> new TintedCollection());
	}

	public void flushInto(SubmitNodeStorage target) {
		this.getSubmitsPerOrder().forEach((order, collection) -> {
			final List<FeatureRenderPhase<?>> phases = collection.allPhases();
			final List<FeatureRenderPhase<?>> targetPhases = target.order(order).allPhases();
			for (int i = 0; i < phases.size(); i++) {
				flushPhase(phases.get(i), targetPhases.get(i));
			}
		});
		flushPhase(this.seeThrough(), target.seeThrough());
	}

	@SuppressWarnings("unchecked")
	private static void flushPhase(FeatureRenderPhase<?> phase, FeatureRenderPhase<?> target) {
		phase.sortInto((submit, _) -> ((FeatureRenderPhase<SubmitNode>) target).submit(submit));
	}

	private final class TintedCollection extends SubmitNodeCollection {
		private TintedCollection() {
			super(TintedSubmitNodeCollector.this.useImprovedTransparency, TintedSubmitNodeCollector.this.seeThrough());
		}

		private int tint(int color) {
			return ARGB.alphaBlend(color, TintedSubmitNodeCollector.this.tintColor);
		}

		@Override
		public <S> void submitModel(
			@NonNull Model<? super S> model,
			@NonNull S state,
			@NonNull PoseStack poseStack,
			@NonNull RenderType renderType,
			int lightCoords,
			int overlayCoords,
			int tintedColor,
			@Nullable UvMapping uvMapping,
			int outlineColor
		) {
			super.submitModel(
				model, state, poseStack, renderType, lightCoords, overlayCoords,
				this.tint(tintedColor),
				uvMapping, outlineColor
			);
		}

		@Override
		public void submitItem(
			@NonNull PoseStack poseStack,
			@NonNull ItemDisplayContext displayContext,
			int lightCoords,
			int overlayCoords,
			int outlineColor,
			int @NonNull [] tintLayers,
			@NonNull ItemQuads quads,
			ItemStackRenderState.@NonNull FoilType foilType
		) {
			// Tint every... tint
			final int[] tintedLayers = Arrays.stream(tintLayers).map(this::tint).toArray();
			// Tint every quad, thanks NeoForge
			final List<BakedQuad> tintedQuads = quads.all().stream().map(quad -> {
				final int layer = quad.materialInfo().tintIndex();
				if (layer >= 0 && layer < tintLayers.length) return quad; // Already tinted like leather and potions.
				final MutableQuad tintedQuad = new MutableQuad().setFrom(quad);
				for (int vertex = 0; vertex < 4; vertex++)
					tintedQuad.setColor(vertex, this.tint(quad.bakedColors().color(vertex)));
				return tintedQuad.toBakedQuad();
			}).toList();
			super.submitItem(poseStack, displayContext, lightCoords, overlayCoords, outlineColor, tintedLayers, ItemQuads.split(tintedQuads), foilType);
		}
	}
}
