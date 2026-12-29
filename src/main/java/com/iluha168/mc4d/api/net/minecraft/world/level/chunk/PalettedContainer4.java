package com.iluha168.mc4d.api.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.jspecify.annotations.NonNull;

/**
 * Implemented by {@link PalettedContainer}.
 */
public interface PalettedContainer4<T> {
	default T getAndSet(int x, int y, int z, int w, T value) { throw Err4.unimplemented(); }
	default T getAndSetUnchecked(int x, int y, int z, int w, T value) { throw Err4.unimplemented(); }
	default void set(int x, int y, int z, int w, T value) { throw Err4.unimplemented(); }
	default void setUnchecked(int x, int y, int z, int w, T value) { throw Err4.unimplemented(); }
	default void fillUnchecked(int fromX, int fromY, int fromZ, int fromW, int toX, int toY, int toZ, int toW, T value) { throw Err4.unimplemented(); }
	default T get(int x, int y, int z, int w) { throw Err4.unimplemented(); }

	/**
	 * Implemented by the same classes that implement {@link PalettedContainer.Initializer}.
	 */
	@FunctionalInterface
	interface Initializer<T> extends PalettedContainer.Initializer<T> {
		@Override
		@Deprecated
		default @NonNull T get(int x, int y, int z) {
			throw Err4.arguments3("PalettedContainer4.Initializer#get");
		}
		T get(int x, int y, int z, int w);
	}
}
