package com.iluha168.mc4d.api.net.minecraft.advancements.predicates;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.advancements.predicates.DistancePredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;

/**
 * Implemented by {@link DistancePredicate}.
 */
public interface DistancePredicate4 {
	default MinMaxBounds.Doubles w() { throw Err4.unimplemented(); }
	default void setW(MinMaxBounds.Doubles w) { throw Err4.unimplemented(); }

	static DistancePredicate from(MinMaxBounds.Doubles x, MinMaxBounds.Doubles y, MinMaxBounds.Doubles z, MinMaxBounds.Doubles w, MinMaxBounds.Doubles horizontal, MinMaxBounds.Doubles absolute) {
		DistancePredicate predicate = new DistancePredicate(x, y, z, horizontal, absolute);
		predicate.setW(w);
		return predicate;
	}

	default boolean matches(double x0, double y0, double z0, double w0, double x1, double y1, double z1, double w1) { throw Err4.unimplemented(); }
}
