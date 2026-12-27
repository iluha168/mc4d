package com.iluha168.mc4d.coremod.redirect;

import com.google.common.collect.ImmutableList;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.List;
import java.util.Map;

/**
 * Describes a pattern in a method's arguments (basically simplest mixinextras expression, but for bytecode),
 * and what argument to add after it.
 *
 * @param pattern Instructions that calculate the arguments, looked for in bytecode.
 * @param addition New instructions which will calculate the additional argument.
 */
public record ArgumentPattern(
	ImmutableList<AbstractInsnNode> pattern,
	ImmutableList<AbstractInsnNode> addition
) {
	/**
	 * Load of any local variable, the engine checks that it is the same value everywhere in the {@link #pattern}.
	 * During {@link #addition}, this anchor gets replaced with that same actual value.
	 * <p>
	 * Do not even suggest making this match method calls (e.g. `?.pos().x, ?.pos().y, ?.pos().z`), it is impossible to prove they are pure and thread-safe.
	 */
	public static final VarInsnNode SAME_VALUE_ANCHOR = new VarInsnNode(Opcodes.ALOAD, -1);

	/** {@return a new argument addition ready to paste} */
	InsnList match(List<AbstractInsnNode> instructions) {
		if (this.pattern.size() > instructions.size()) {
			// There are not even enough instructions to match the pattern.
			return null;
		}
		// The real value of the SAME_VALUE_ANCHOR template.
		VarInsnNode anchor = null;

		for (int i = 0; i < this.pattern.size(); i++) {
			final AbstractInsnNode actual = instructions.get(i);
			final AbstractInsnNode expected = this.pattern.get(i);
			if (!matches(actual, expected)) return null;

			if (expected == SAME_VALUE_ANCHOR && actual instanceof VarInsnNode load) {
				// Enforcement behind "the anchor is the same value everywhere"
				if (anchor != null && anchor.var != load.var) return null;
				// Remember the anchor for the comparison above.
				anchor = load;
			}
		}

		// Matches! Copy the new argument over, filling the template anchor.
		final InsnList result = new InsnList();
		for (final AbstractInsnNode added : this.addition)
			//noinspection DataFlowIssue
			result.add((added == SAME_VALUE_ANCHOR ? anchor : added).clone(Map.of()));
		return result;
	}

	private static boolean matches(AbstractInsnNode actual, AbstractInsnNode expected) {
		if (actual.getOpcode() != expected.getOpcode()) return false;
		return switch (expected) {
			case FieldInsnNode field -> actual instanceof FieldInsnNode access && access.owner.equals(field.owner) && access.name.equals(field.name);
			case LdcInsnNode constant -> actual instanceof LdcInsnNode load && load.cst.equals(constant.cst);

			// Always allow the anchor to match, because it is a template, and is verified separately above.
			case VarInsnNode variable -> expected == SAME_VALUE_ANCHOR
				|| actual instanceof VarInsnNode load && load.var == variable.var;
			// The method owner is not compared deliberately because it is different in subclasses.
			case MethodInsnNode method -> actual instanceof MethodInsnNode call && call.name.equals(method.name) && call.desc.equals(method.desc);
			// Zero operand instruction, matching opcode is enough.
			case InsnNode _ -> true;
			default -> throw new UnsupportedOperationException("Unsupported node type " + expected.getClass().getSimpleName());
		};
	}
}