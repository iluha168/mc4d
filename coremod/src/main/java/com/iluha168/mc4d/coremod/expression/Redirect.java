package com.iluha168.mc4d.coremod.expression;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * @param from The call, looked for in bytecode.
 * @param to The call to replace with.
 * @param additions How to modify the arguments for the new signature.
 *                  All Map entries must match at once (AND).
 *                  A key is the index of the first argument of its available patterns (OR).
 */
public record Redirect(
	MethodInsnNode from,
	MethodInsnNode to,
	Map<Integer, List<Supplier<Expression>>> additions
) {
	/** {@return whether the call was changed} */
	public boolean apply(ClassNode classNode, MethodNode method, MethodInsnNode call) throws AnalyzerException {
		if (!(call.getOpcode() == this.from.getOpcode()
			&& call.owner.equals(this.from.owner)
			&& call.name.equals(this.from.name)
			&& call.desc.equals(this.from.desc))
		) {
			// Wrong call, does not match.
			return false;
		}

		// What is on the stack, for each instruction, at different moment in the program
		final @Nullable Frame<SourceValue>[] frames = new Analyzer<>(new SourceInterpreter()).analyzeAndComputeMaxs(classNode.name, method);
		final Frame<SourceValue> stack = frames[method.instructions.indexOf(call)];
		// From analyzeAndComputeMaxs: "A given frame is null if and only if the corresponding instruction cannot be reached (dead code)."
		if (stack == null) return false;

		final int firstArgumentStackIndex = stack.getStackSize() - Type.getArgumentCount(call.desc);
		final List<@Nullable AbstractInsnNode> boundaries = findArgumentBoundaries(method.instructions, frames, call, firstArgumentStackIndex);

		// Queue modifying for later, after everything matched (AND)
		final List<Runnable> replacements = new ArrayList<>();

		for (final var entry : this.additions.entrySet()) {
			final AbstractInsnNode beginArgumentList = boundaries.get(entry.getKey());
			if (beginArgumentList == null) return false;

			for (final Supplier<Expression> pattern : entry.getValue()) {
				// Check that the expression matches
				final AbstractInsnNodeIterator cursor = new AbstractInsnNodeIterator(beginArgumentList);
				final Expression expression = pattern.get();
				if (!expression.consume(cursor)) continue;

				// Check that the cursor did not just stop in the middle of an argument after parsing. Pun not intended
				// e.g. selector for ABCD matched in [AB][CDE] without consuming E.
				final AbstractInsnNode end = cursor.next();
				if (end != call && !boundaries.contains(end)) continue;

				final AbstractInsnNode last = end.getPrevious();
				replacements.add(() -> {
					// Write new bytecode
					final InsnList replacement = new InsnList();
					expression.emit(replacement);
					method.instructions.insertBefore(beginArgumentList, replacement);
					// Remove the bytecode that matched
					final AbstractInsnNode afterLast = last.getNext();
					AbstractInsnNode node = beginArgumentList;
					while (node != afterLast) {
						final AbstractInsnNode next = node.getNext();
						if (isNodeFunctional(node)) method.instructions.remove(node);
						node = next;
					}
				});
				break;
			}
		}

		// AND. Must match all Map entries at once.
		if (replacements.size() != this.additions.size()) return false;

		if (call.name.equals("<init>")) {
			// `new Class(...)` in bytecode is:
			// NEW Class                   <- our New
			// DUP                         <- our dup (node before the first argument)
			// ... arguments ...
			// INVOKESPECIAL Class.<init>  <- modified after this `if`
			final AbstractInsnNode dup = stack.getStack(firstArgumentStackIndex - 1).insns.iterator().next();
			if (dup.getOpcode() == Opcodes.DUP && dup.getPrevious() instanceof TypeInsnNode New) {
				if (this.to.name.equals("<init>")) {
					New.desc = this.to.owner; // Change the "Class" to match the one in invoke
				} else {
					// Redirecting a `new` to a regular call, stripping the special markers
					method.instructions.remove(New);
					method.instructions.remove(dup);
				}
			} else {
				return false; // super(...) and this(...) have no NEW
			}
		}

		// Matches! Replace the arguments and the call.
		replacements.forEach(Runnable::run);
		method.instructions.set(call, this.to.clone(Map.of()));
		return true;
	}

	/**
	 * {@return a list for every argument, the start of its instructions.
	 * An element is null if the argument has no instruction of its own, e.g. when DUP2 pushes two arguments at once}
	 */
	private static List<@Nullable AbstractInsnNode> findArgumentBoundaries(InsnList instructions, @Nullable Frame<SourceValue>[] frames, MethodInsnNode call, int firstArgumentStackIndex) {
		final int argumentCount = Type.getArgumentCount(call.desc);
		final @Nullable AbstractInsnNode[] boundaries = new AbstractInsnNode[argumentCount];

		// Where to start iterating for each argument. We iterate backwards, starting with the last argument, and its end is right before the beginning of the call.
		// [ A ] [ B ] INVOKE
		//          <-| here
		int end = instructions.indexOf(call);
		for (int argumentI = argumentCount - 1; argumentI >= 0; argumentI--) {
			// How we detect argument boundaries: an argument starts, when the stack contains exactly the amount of values, as the amount of arguments that go before it
			for (int i = end - 1; i >= 0; i--) {
				final Frame<SourceValue> frame = frames[i];
				if (frame == null) continue;
				final int amountOfArguments = frame.getStackSize();
				if (firstArgumentStackIndex + argumentI < amountOfArguments) continue;
				if (firstArgumentStackIndex + argumentI == amountOfArguments) {
					boundaries[argumentI] = instructions.get(i);
					// We have found the boundary of this argument, the previous argument ends where this one starts.
					// [ A ] [ B ] INVOKE
					//    <-| here
					end = i;
				}
				break;
			}
		}
		return Arrays.asList(boundaries);
	}

	static boolean isNodeFunctional(AbstractInsnNode node) {
		return node.getOpcode() != -1 || node instanceof FrameNode;
	}
}
