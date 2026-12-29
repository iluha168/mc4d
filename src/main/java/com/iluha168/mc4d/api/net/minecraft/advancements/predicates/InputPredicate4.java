package com.iluha168.mc4d.api.net.minecraft.advancements.predicates;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.advancements.predicates.InputPredicate;

import java.util.Optional;

/**
 * Implemented by {@link net.minecraft.advancements.predicates.InputPredicate}.
 */
@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public interface InputPredicate4 {
	default Optional<Boolean> ana() { throw Err4.unimplemented(); }
	default Optional<Boolean> kata() { throw Err4.unimplemented(); }

	default void setAna(Optional<Boolean> ana) { throw Err4.unimplemented(); }
	default void setKata(Optional<Boolean> kata) { throw Err4.unimplemented(); }

	static InputPredicate from(
		Optional<Boolean> forward,
		Optional<Boolean> backward,
		Optional<Boolean> left,
		Optional<Boolean> right,
		Optional<Boolean> ana,
		Optional<Boolean> kata,
		Optional<Boolean> jump,
		Optional<Boolean> sneak,
		Optional<Boolean> sprint
	) {
		InputPredicate predicate = new InputPredicate(forward, backward, left, right, jump, sneak, sprint);
		predicate.setAna(ana);
		predicate.setKata(kata);
		return predicate;
	}
}
