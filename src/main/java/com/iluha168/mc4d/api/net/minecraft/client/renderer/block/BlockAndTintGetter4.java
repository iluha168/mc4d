package com.iluha168.mc4d.api.net.minecraft.client.renderer.block;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * All implementations of {@link BlockAndTintGetter} also implement {@link BlockAndTintGetter4}.
 */
public interface BlockAndTintGetter4 {
	/** The camera W that block models from this getter are viewed at. */
	double cameraW();

	/**
	 * Custom class, not a vanilla fix.
	 * Used for displaying specific 3D models out of W-ranged models without a real camera.
	 */
	// Java, PLEASE let me subclass an anonymous class!!!
	record EMPTY4(double cameraW) implements BlockAndTintGetter, BlockAndTintGetter4 {
		@Override
		public @NonNull CardinalLighting cardinalLighting() {
			return EMPTY.cardinalLighting();
		}

		@Override
		public @NonNull LevelLightEngine getLightEngine() {
			return EMPTY.getLightEngine();
		}

		@Override
		public int getBlockTint(@NonNull BlockPos pos, @NonNull ColorResolver color) {
			return EMPTY.getBlockTint(pos, color);
		}

		@Override
		public @Nullable BlockEntity getBlockEntity(@NonNull BlockPos pos) {
			return EMPTY.getBlockEntity(pos);
		}

		@Override
		public @NonNull BlockState getBlockState(@NonNull BlockPos pos) {
			return EMPTY.getBlockState(pos);
		}

		@Override
		public @NonNull FluidState getFluidState(@NonNull BlockPos pos) {
			return EMPTY.getFluidState(pos);
		}

		@Override
		public int getHeight() {
			return EMPTY.getHeight();
		}

		@Override
		public int getMinY() {
			return EMPTY.getMinY();
		}
	}
}
