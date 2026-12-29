package com.iluha168.mc4d.api.net.minecraft.server.commands;

import com.iluha168.mc4d.util.Err4;
import org.jetbrains.annotations.ApiStatus;

/**
 * Mirrors {@link net.minecraft.server.commands.ForceLoadCommand}.
 */
public interface ForceLoadCommand4 {
	/**
	 * Implemented by {@code ForceLoadCommand.ForceLoadParams}, which is private.
	 */
	interface ForceLoadParams {
		@ApiStatus.Internal
		default void setMinChunkW(int minChunkW) { throw Err4.unimplemented(); }

		@ApiStatus.Internal
		default void setMaxChunkW(int maxChunkW) { throw Err4.unimplemented(); }
	}
}
