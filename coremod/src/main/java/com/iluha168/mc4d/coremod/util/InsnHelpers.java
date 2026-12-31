package com.iluha168.mc4d.coremod.util;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

public final class InsnHelpers {
	private InsnHelpers() {}

	/** {@return whether the instruction calls the given method, <b>on the given class or any of its subclasses</b>} */
	public static boolean isInvoke(AbstractInsnNode node, MethodInsnNode expected) {
		return node instanceof MethodInsnNode call
			&& call.getOpcode() == expected.getOpcode()
			&& call.name.equals(expected.name)
			&& call.desc.equals(expected.desc)
			&& BytecodeReader.instanceOf(call.owner, expected.owner);
	}
}
