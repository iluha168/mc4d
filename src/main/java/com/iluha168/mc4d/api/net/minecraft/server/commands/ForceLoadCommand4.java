package com.iluha168.mc4d.api.net.minecraft.server.commands;

import org.jetbrains.annotations.ApiStatus;

/**
 * Mirrors {@link net.minecraft.server.commands.ForceLoadCommand}.
 */
public interface ForceLoadCommand4 {
	/**
	 * Implemented by {@link ForceLoadCommand.ForceLoadParams}.
	 */
	interface ForceLoadParams {
		@ApiStatus.Internal
		void setMinChunkW(int minChunkW);

		@ApiStatus.Internal
		void setMaxChunkW(int maxChunkW);
	}
}
