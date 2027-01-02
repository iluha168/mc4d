package com.iluha168.mc4d.coremod.expression;

import com.iluha168.mc4d.coremod.util.InsnHelpers;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Building blocks, syntax sugar, for making and reusing {@link Expression}s.
 */
public final class ExpressionBuilder {
	private ExpressionBuilder() {}

	/** Matches always, consumes 0 bytecode, writes nothing. */
	public static final Expression NOOP = Expression.of(_ -> {});

	/** Simply runs the provided {@link Expression}s one after another. */
	public static Expression sequence(final Expression... parts) {
		return Expression.of(
			cursor -> {
				for (int i = 0; i < parts.length; i++) {
					if (parts[i].consume(cursor)) continue;
					while (--i >= 0) parts[i].reset();
					return false;
				}
				return true;
			},
			output -> {
				for (final Expression part : parts) part.emit(output);
			},
			() -> {
				for (final Expression part : parts) part.reset();
			}
		);
	}

	/**
	 * Creates an expression, which attempts to match the given expression,
	 * and if it does not, consumes nothing and emits nothing.
	 * <p>
	 * Stateful! The choice must be the same every time.
	 */
	public static Expression optional(final Expression expression) {
		return or(expression, NOOP);
	}

	/** Matches always, consumes 0 bytecode. Writes new instructions at its position. */
	public static Expression insert(Expression... parts) {
		return Expression.of(sequence(parts)::emit);
	}

	/**
	 * Creates an expression, which has to be the same one everywhere the created expression is used, like {@link #anchor()}
	 * But every use of the instance must match the same provided expression, out of many provided expressions (short-circuiting OR).
	 * Emits that same expression it matched.
	 * <p>
	 * Stateful! Create a new one if you do not want the anchoring behavior.
	 */
	public static Expression or(final Expression... alternatives) {
		final Queue<Expression> matched = new ArrayDeque<>();
		return Expression.of(
			cursor -> {
				final Expression chosen = matched.peek();
				if (chosen != null) {
					return chosen.consume(cursor) && matched.add(chosen);
				}
				for (final Expression alternative : alternatives) {
					final AbstractInsnNodeIterator attempt = cursor.copy();
					if (!alternative.consume(attempt)) continue;
					cursor.set(attempt);
					return matched.add(alternative);
				}
				return false;
			},
			output -> matched.element().emit(output),
			() -> matched.remove().reset()
		);
	}

	/**
	 * Wildcard for skipping an argument. Just re-emits it back.
	 * <p>
	 * Stateful! Create a new one for every argument.
	 */
	public static Expression argument() {
		final AtomicReference<List<AbstractInsnNode>> argument = new AtomicReference<>(List.of());
		return Expression.of(
			cursor -> {
				argument.set(cursor.nextArgument());
				return !argument.get().isEmpty();
			},
			output -> {
				final MethodNode copy = new MethodNode();
				for (final AbstractInsnNode node : argument.get()) node.accept(copy);
				output.add(copy.instructions);
			},
			() -> argument.set(List.of())
		);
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
		final Queue<VarInsnNode> variable = new ArrayDeque<>();
		return Expression.single(
			node -> node instanceof VarInsnNode load && load.getOpcode() >= Opcodes.ILOAD && load.getOpcode() <= Opcodes.ALOAD
				&& (variable.isEmpty() || InsnHelpers.isSame(variable.element(), load))
				&& variable.add(load),
			() -> new VarInsnNode(variable.element().getOpcode(), variable.element().var),
			variable::remove
		);
	}

	/** Zero operand instruction. */
	private static Expression opcode(int opcode) {
		return Expression.single(
			node -> node.getOpcode() == opcode,
			() -> new InsnNode(opcode)
		);
	}
	public static final Expression opcodeNull = opcode(Opcodes.ACONST_NULL);
	public static final Expression opcodeAddInt = opcode(Opcodes.IADD);
	public static final Expression opcodeSubInt = opcode(Opcodes.ISUB);
	public static final Expression opcodeAddDouble = opcode(Opcodes.DADD);
	public static final Expression opcodeAddFloat = opcode(Opcodes.FADD);
	public static final Expression opcodeSubFloat = opcode(Opcodes.FSUB);
	public static final Expression opcodeSubDouble = opcode(Opcodes.DSUB);
	public static final Expression opcodeMulInt = opcode(Opcodes.IMUL);
	public static final Expression opcodeNegInt = opcode(Opcodes.INEG);
	public static final Expression opcodeMulFloat = opcode(Opcodes.FMUL);
	public static final Expression opcodeMulDouble = opcode(Opcodes.DMUL);
	public static final Expression opcodeDivFloat = opcode(Opcodes.FDIV);
	public static final Expression opcodeDivDouble = opcode(Opcodes.DDIV);
	public static final Expression opcodeCastIntToDouble = opcode(Opcodes.I2D);
	public static final Expression opcodeCastFloatToDouble = opcode(Opcodes.F2D);

	public static Expression constant(@Nullable Object value) {
		if (value == null) return opcodeNull;
		return Expression.single(
			node -> value.equals(getConstant(node)),
			() -> new LdcInsnNode(value)
		);
	}
	public static final Expression constant0d = constant(0.0);

	/** {@return constant pushed by the instruction} */
	private static @Nullable Object getConstant(AbstractInsnNode node) {
		final int opcode = node.getOpcode();
		return switch (opcode) {
			case Opcodes.ICONST_M1, Opcodes.ICONST_0, Opcodes.ICONST_1, Opcodes.ICONST_2,
				Opcodes.ICONST_3, Opcodes.ICONST_4, Opcodes.ICONST_5 -> opcode - Opcodes.ICONST_0;
			case Opcodes.LCONST_0, Opcodes.LCONST_1 -> (long) (opcode - Opcodes.LCONST_0);
			case Opcodes.FCONST_0, Opcodes.FCONST_1, Opcodes.FCONST_2 -> (float) (opcode - Opcodes.FCONST_0);
			case Opcodes.DCONST_0, Opcodes.DCONST_1 -> (double) (opcode - Opcodes.DCONST_0);
			case Opcodes.BIPUSH, Opcodes.SIPUSH -> ((IntInsnNode) node).operand;
			case Opcodes.LDC -> ((LdcInsnNode) node).cst;
			default -> null;
		};
	}

	/**
	 * Creates an expression, that matches any constant. Emits the constant it matched.
	 * <p>
	 * Stateful! Create a new one for every constant.
	 */
	public static Expression constant() {
		final AtomicReference<AbstractInsnNode> constant = new AtomicReference<>();
		return Expression.single(
			node -> {
				if (node.getOpcode() < Opcodes.ACONST_NULL || node.getOpcode() > Opcodes.LDC) return false;
				constant.set(node);
				return true;
			},
			() -> constant.get().clone(Map.of()),
			() -> constant.set(null)
		);
	}

	/**
	 * Creates an expression, that matches any non-null constant, which has to be the same one everywhere the created expression is used.
	 * Emits the constant it matched.
	 * <p>
	 * Stateful! Create a new anchor for every constant.
	 */
	public static Expression anchorConstant() {
		final Queue<Object> constant = new ArrayDeque<>();
		return Expression.single(
			node -> {
				final Object value = getConstant(node);
				return value != null && (constant.isEmpty() || constant.element().equals(value)) && constant.add(value);
			},
			() -> new LdcInsnNode(constant.element()),
			constant::remove
		);
	}

	/**
	 * Creates an expression matching any field read, on any instance, which has to be the same one everywhere the created expression is used.
	 * Emits the field access it matched.
	 * <p>
	 * Does not match the object the field is read from. In bytecode, that is not a thing, use {@link #anchor} before this expression in a {@link #sequence}.
	 * Does not match static fields.
	 * <p>
	 * Stateful! Create a new anchor for every field.
	 */
	public static Expression anchorField() {
		final Queue<FieldInsnNode> expected = new ArrayDeque<>();
		return Expression.single(
			node -> node instanceof FieldInsnNode actual && actual.getOpcode() == Opcodes.GETFIELD
				&& (expected.isEmpty() || InsnHelpers.isSame(expected.element(), actual))
				&& expected.add(actual),
			() -> new FieldInsnNode(Opcodes.GETFIELD, expected.element().owner, expected.element().name, expected.element().desc),
			expected::remove
		);
	}

	public static Expression getField(String owner, String name, String desc) {
		final FieldInsnNode access = new FieldInsnNode(Opcodes.GETFIELD, owner, name, desc);
		return Expression.single(
			node -> InsnHelpers.isField(node, access),
			() -> access.clone(Map.of())
		);
	}

	public static Expression invoke(int opcode, String owner, String name, String desc) {
		return invoke(opcode, owner, name, desc, opcode == Opcodes.INVOKEINTERFACE);
	}

	public static Expression invoke(int opcode, String owner, String name, String desc, boolean isInterface) {
		final MethodInsnNode call = new MethodInsnNode(opcode, owner, name, desc, isInterface);
		return Expression.single(
			node -> InsnHelpers.isInvoke(node, call),
			() -> call.clone(Map.of())
		);
	}

	public static Expression cast(String type) {
		return Expression.single(
			node -> InsnHelpers.isCast(node, type),
			() -> new TypeInsnNode(Opcodes.CHECKCAST, type)
		);
	}

}
