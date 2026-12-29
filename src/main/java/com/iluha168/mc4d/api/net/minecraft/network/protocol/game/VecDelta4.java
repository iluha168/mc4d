package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.game.VecDelta;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link VecDelta}.
 */
public interface VecDelta4 {
	boolean hasDeltaW();

	/**
	 * Implemented by {@link VecDelta.Linear}.
	 */
	interface Linear extends VecDelta4 {
		default short wa() { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default void setWa(short wa) { throw Err4.unimplemented(); }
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
			default short wa() { throw Err4.unimplemented(); }
			@ApiStatus.Internal
			default void setWa(short wa) { throw Err4.unimplemented(); }
		}
	}
}
