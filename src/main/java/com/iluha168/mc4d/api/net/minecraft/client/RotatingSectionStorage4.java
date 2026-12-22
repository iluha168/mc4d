package com.iluha168.mc4d.api.net.minecraft.client;

import net.minecraft.client.RotatingSectionStorage;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link RotatingSectionStorage}.
 */
public interface RotatingSectionStorage4<T extends RotatingSectionStorage.Value> {
	@Nullable T getValue(int sectionX, int sectionY, int sectionZ, int sectionW);
}
