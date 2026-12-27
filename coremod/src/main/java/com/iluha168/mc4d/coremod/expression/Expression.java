package com.iluha168.mc4d.coremod.expression;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;

import java.util.Iterator;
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
	 * The implementer must move the cursor past the instructions this expression recognizes.
	 * @return whether the instructions matched.
	 */
	boolean consume(Iterator<AbstractInsnNode> cursor);

	/**
	 * What to write instead of the consumed part.
	 */
	void emit(InsnList output);

	/** Allows to write both methods as lambdas. The most low-level you can possibly be. */
	static Expression of(Predicate<Iterator<AbstractInsnNode>> consumer, Consumer<InsnList> emitter) {
		return new Expression() {
			@Override
			public boolean consume(Iterator<AbstractInsnNode> cursor) {
				return consumer.test(cursor);
			}

			@Override
			public void emit(InsnList output) {
				emitter.accept(output);
			}
		};
	}

	/** Consumes exactly 1 node, and emits exactly 1 node. */
	static Expression single(Predicate<AbstractInsnNode> consumer, Supplier<AbstractInsnNode> emitter) {
		return of(
			cursor -> consumer.test(cursor.next()),
			output -> output.add(emitter.get())
		);
	}
}
