package com.iluha168.mc4d.coremod.util;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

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

	/** {@return whether the instruction accesses the same field, <b>on the given class or any of its subclasses</b>} */
	public static boolean isField(AbstractInsnNode node, FieldInsnNode expected) {
		return node instanceof FieldInsnNode access
			&& access.getOpcode() == expected.getOpcode()
			&& access.name.equals(expected.name)
			&& access.desc.equals(expected.desc)
			&& BytecodeReader.instanceOf(access.owner, expected.owner);
	}

	/** {@return whether the instruction casts to exactly the given type} */
	public static boolean isCast(AbstractInsnNode node, String type) {
		return node instanceof TypeInsnNode cast && cast.getOpcode() == Opcodes.CHECKCAST && cast.desc.equals(type);
	}

	/** {@return whether both instructions access the same field in the same way, <b>on exactly the same class</b>} */
	public static boolean isSame(FieldInsnNode a, FieldInsnNode b) {
		return a.getOpcode() == b.getOpcode() && a.owner.equals(b.owner) && a.name.equals(b.name) && a.desc.equals(b.desc);
	}

	/** {@return whether both instructions access the same local variable in the same way} */
	public static boolean isSame(VarInsnNode a, VarInsnNode b) {
		return a.getOpcode() == b.getOpcode() && a.var == b.var;
	}
}
