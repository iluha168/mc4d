package com.iluha168.mc4d.api.net.minecraft.commands.suggestions;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.commands.suggestions.SuggestionContext;

/**
 * Implemented by {@link SuggestionContext}.
 */
public interface SuggestionContext4 {
	/**
	 * Implemented by {@link SuggestionContext.TextCoordinates}.
	 */
	interface TextCoordinates {
		default String w() { throw Err4.unimplemented(); }
		default void setW(String w) { throw Err4.unimplemented(); }
	}
}
