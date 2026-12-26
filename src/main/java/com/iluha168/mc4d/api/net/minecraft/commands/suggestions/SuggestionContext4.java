package com.iluha168.mc4d.api.net.minecraft.commands.suggestions;

import net.minecraft.commands.suggestions.SuggestionContext;

/**
 * Implemented by {@link SuggestionContext}.
 */
public interface SuggestionContext4 {
	/**
	 * Implemented by {@link SuggestionContext.TextCoordinates}.
	 */
	interface TextCoordinates {
		static TextCoordinates as(SuggestionContext.TextCoordinates coordinates) {
			return (TextCoordinates) (Object) coordinates;
		}

		String w();
		void setW(String w);
	}
}
