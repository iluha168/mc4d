package com.iluha168.mc4d.coremod.expression;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Building blocks, syntax sugar, for making and reusing {@link Expression}s.
 */
public final class ExpressionBuilder {
	private ExpressionBuilder() {}

	/** Simply runs the provided {@link Expression}s one after another. */
	public static Expression sequence(final Expression... parts) {
		return Expression.of(
			cursor -> {
				for (final Expression part : parts)
					if (!part.consume(cursor)) return false;
				return true;
			},
			output -> {
				for (final Expression part : parts) part.emit(output);
			}
		);
	}

	/** Matches always, consumes 0 bytecode. Writes new instructions at its position. */
	public static Expression insert(Expression... parts) {
		return Expression.of(_ -> true, sequence(parts)::emit);
	}

	/**
	 * Creates an expression, that matches a variable, which has to be the same one everywhere the created expression is used.
	 * Emits the variable it matched.
	 * <p>
	 * Stateful! Create a new anchor for every variable.
	 * <p>
	 * Do not even suggest making this match method calls (e.g. `?.pos().x, ?.pos().y, ?.pos().z`), it is impossible to prove they are pure and thread-safe.
	 */
	public static Expression anchor() {
		final AtomicInteger variable = new AtomicInteger(-1);
		return Expression.single(
			node -> node instanceof VarInsnNode load && load.getOpcode() == Opcodes.ALOAD
				&& (variable.compareAndSet(-1, load.var) || variable.get() == load.var),
			() -> new VarInsnNode(Opcodes.ALOAD, variable.get())
		);
	}

	/** Zero operand instruction. */
	public static Expression opcode(int opcode) {
		return Expression.single(
			node -> node.getOpcode() == opcode,
			() -> new InsnNode(opcode)
		);
	}

	public static Expression constant(Object value) {
		return Expression.single(
			node -> node instanceof LdcInsnNode load && load.cst.equals(value),
			() -> new LdcInsnNode(value)
		);
	}

	public static Expression getField(String owner, String name, String desc) {
		return Expression.single(
			node -> node instanceof FieldInsnNode access
				&& access.getOpcode() == Opcodes.GETFIELD
				&& access.owner.equals(owner)
				&& access.name.equals(name),
			() -> new FieldInsnNode(Opcodes.GETFIELD, owner, name, desc)
		);
	}

	public static Expression invoke(int opcode, String owner, String name, String desc) {
		return Expression.single(
			// The method owner is not compared deliberately because it is different in subclasses.
			node -> node instanceof MethodInsnNode call
				&& call.getOpcode() == opcode
				&& call.name.equals(name)
				&& call.desc.equals(desc),
			() -> new MethodInsnNode(opcode, owner, name, desc)
		);
	}

	public static Expression cast(String type) {
		return Expression.single(
			node -> node instanceof TypeInsnNode cast && cast.getOpcode() == Opcodes.CHECKCAST && cast.desc.equals(type),
			() -> new TypeInsnNode(Opcodes.CHECKCAST, type)
		);
	}

}
