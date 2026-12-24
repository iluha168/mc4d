package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.game.VecDelta;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link VecDelta}.
 */
public interface VecDelta4 {
	static VecDelta4 as(VecDelta delta) {
		return (VecDelta4) (Object) delta;
	}

	boolean hasDeltaW();

	/**
	 * Implemented by {@link VecDelta.Linear}.
	 */
	interface Linear extends VecDelta4 {
		static VecDelta4.Linear as(VecDelta.Linear delta) {
			return (VecDelta4.Linear) (Object) delta;
		}

		short wa();
		@ApiStatus.Internal
		void setWa(short wa);
	}

	/**
	 * Implemented by {@link VecDelta.Stepped}.
	 */
	interface Stepped extends VecDelta4 {
		int MIN_BYTES_PER_STEP = 9;

		/**
		 * Implemented by {@link VecDelta.Stepped.DeltaStep}.
		 */
		interface DeltaStep {
			static VecDelta4.Stepped.DeltaStep as(VecDelta.Stepped.DeltaStep step) {
				return (VecDelta4.Stepped.DeltaStep) (Object) step;
			}

			short wa();
			@ApiStatus.Internal
			void setWa(short wa);
		}
	}
}
