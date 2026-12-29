package com.iluha168.mc4d.api.net.minecraft.advancements.predicates;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;

/**
 * Implemented by {@link LocationPredicate}.
 */
public interface LocationPredicate4 {
	default boolean matches(ServerLevel level, double x, double y, double z, double w) { throw Err4.unimplemented(); }

	/**
	 * Implemented by {@link LocationPredicate.Builder}.
	 */
	interface Builder {
		// TODO setX and setZ have no references, presumably these predicates are deserialized through LocationPredicate.CODEC. Find the assets and add W.
		default LocationPredicate.Builder setW(MinMaxBounds.Doubles w) { throw Err4.unimplemented(); }
	}

	/**
	 * Implemented by {@link LocationPredicate.PositionPredicate}.
	 */
	interface PositionPredicate {
		default MinMaxBounds.Doubles w() { throw Err4.unimplemented(); }
		default void setW(MinMaxBounds.Doubles w) { throw Err4.unimplemented(); }

		static LocationPredicate.PositionPredicate from(MinMaxBounds.Doubles x, MinMaxBounds.Doubles y, MinMaxBounds.Doubles z, MinMaxBounds.Doubles w) {
			LocationPredicate.PositionPredicate predicate = new LocationPredicate.PositionPredicate(x, y, z);
			predicate.setW(w);
			return predicate;
		}

		static Optional<LocationPredicate.PositionPredicate> of(MinMaxBounds.Doubles x, MinMaxBounds.Doubles y, MinMaxBounds.Doubles z, MinMaxBounds.Doubles w) {
			return x.isAny() && y.isAny() && z.isAny() && w.isAny() ? Optional.empty() : Optional.of(PositionPredicate.from(x, y, z, w));
		}

		default boolean matches(double x, double y, double z, double w) { throw Err4.unimplemented(); }
	}
}

