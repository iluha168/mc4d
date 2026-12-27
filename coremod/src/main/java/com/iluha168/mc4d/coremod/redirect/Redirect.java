package com.iluha168.mc4d.coremod.redirect;

import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * @param from The call, looked for in bytecode.
 * @param to The call to replace with.
 * @param additions How to modify the arguments for the new signature.
 *                  All Map entries must match at once (AND).
 *                  A key is the index of the last argument of its available patterns (OR).
 */
public record Redirect(
	MethodInsnNode from,
	MethodInsnNode to,
	Map<Integer, List<ArgumentPattern>> additions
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

		// What is on the stack before every instruction.
		final Frame<SourceValue>[] frames = new Analyzer<>(new SourceInterpreter()).analyzeAndComputeMaxs(classNode.name, method);
		final Frame<SourceValue> stack = frames[method.instructions.indexOf(call)];

		final int firstArgument = stack.getStackSize() - Type.getArgumentCount(call.desc);

		// Where to insert after -> what to insert.
		final Map<AbstractInsnNode, InsnList> additionsConfirmed = new HashMap<>();

		for (final var entry : this.additions.entrySet()) {
			// The index of the last argument is used to find the last argument node.
			final AbstractInsnNode last = stack.getStack(firstArgument + entry.getKey()).insns.iterator().next();

			for (final ArgumentPattern pattern : entry.getValue()) {
				final InsnList addition = pattern.match(Stream
					.iterate(last, Objects::nonNull, AbstractInsnNode::getPrevious)
					// Actual instructions!! And frames, so stuff like ternaries inside of arguments is not matched.
					.filter(node -> node.getOpcode() != -1 || node instanceof FrameNode)
					// Sanity filter, otherwise could be huge. And any pattern does not need more instructions than its size anyway.
					.limit(pattern.pattern().size())
					.toList()
					.reversed());
				if (addition == null) continue;
				additionsConfirmed.put(last, addition);
				break;
			}
		}

		// AND. Must match all Map entries at once.
		if (additionsConfirmed.size() != this.additions.size()) return false;

		if (call.name.equals("<init>")) {
			// `new Class(...)` in bytecode is:
			// NEW Class                   <- our New
			// DUP                         <- our dup (node before the first argument)
			// ... arguments ...
			// INVOKESPECIAL Class.<init>  <- modified after this `if`
			final AbstractInsnNode dup = stack.getStack(firstArgument - 1).insns.iterator().next();
			if (dup.getPrevious() instanceof TypeInsnNode New) {
				New.desc = this.to.owner; // Change the "Class" to match the one in invoke
			} else {
				return false; // super(...) and this(...) have no NEW
			}
		}

		// Matches! Add the new arguments, and replace the call.
		additionsConfirmed.forEach(method.instructions::insert);
		method.instructions.set(call, this.to.clone(Map.of()));
		return true;
	}
}
