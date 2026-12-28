package com.iluha168.mc4d.coremod.expression;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * A pattern that should be matched, kind of like the one from MixinExtras.
 * Except this one operates on bytecode directly, the only "abstraction" layer is syntax sugar.
 * And instead of Mixin class merging, the expression itself writes the new implementation, also in bytecode.
 */
public interface Expression {
	/**
	 * On success, the implementer must move the cursor past the instructions this expression recognizes.
	 * On failure, any stateful expression must leave the state as it was before the call.
	 * @return whether the instructions matched.
	 */
	boolean consume(AbstractInsnNodeIterator cursor);

	/**
	 * What to write instead of the consumed part.
	 */
	void emit(InsnList output);

	/** Clear the state saved by the last successful {@link #consume}. */
	void reset();

	/** Stateless expression. */
	static Expression of(Consumer<InsnList> emitter) {
		return of(_ -> true, emitter, () -> {});
	}

	/** Allows to write all methods as lambdas. The most low-level you can possibly be. */
	static Expression of(Predicate<AbstractInsnNodeIterator> consumer, Consumer<InsnList> emitter, Runnable resetter) {
		return new Expression() {
			@Override
			public boolean consume(AbstractInsnNodeIterator cursor) {
				return consumer.test(cursor);
			}

			@Override
			public void emit(InsnList output) {
				emitter.accept(output);
			}

			@Override
			public void reset() {
				resetter.run();
			}
		};
	}

	/** Consumes exactly 1 node, and emits exactly 1 node. */
	static Expression single(Predicate<AbstractInsnNode> consumer, Supplier<AbstractInsnNode> emitter) {
		return single(consumer, emitter, () -> {});
	}

	/** Consumes exactly 1 node, and emits exactly 1 node. */
	static Expression single(Predicate<AbstractInsnNode> consumer, Supplier<AbstractInsnNode> emitter, Runnable resetter) {
		return of(
			cursor -> consumer.test(cursor.next()),
			output -> output.add(emitter.get()),
			resetter
		);
	}
}
