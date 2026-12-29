package com.iluha168.mc4d.api.net.minecraft.world.entity.player;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.player.Input;

/**
 * Implemented by {@link Input}.
 */
public interface Input4 {
	default boolean ana() { throw Err4.unimplemented(); }
	default boolean kata() { throw Err4.unimplemented(); }

	default void setAna(boolean ana) { throw Err4.unimplemented(); }
	default void setKata(boolean kata) { throw Err4.unimplemented(); }
}
