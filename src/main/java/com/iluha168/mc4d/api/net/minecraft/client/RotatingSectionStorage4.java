package com.iluha168.mc4d.api.net.minecraft.client;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.client.RotatingSectionStorage;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link RotatingSectionStorage}.
 */
public interface RotatingSectionStorage4<T extends RotatingSectionStorage.Value> {
	@Nullable
	default T getValue(int sectionX, int sectionY, int sectionZ, int sectionW) { throw Err4.unimplemented(); }
}
