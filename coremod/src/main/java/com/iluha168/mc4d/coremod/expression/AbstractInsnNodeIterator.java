package com.iluha168.mc4d.coremod.expression;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.tree.AbstractInsnNode;

import java.util.NoSuchElementException;

/** A position in the bytecode. */
public final class AbstractInsnNodeIterator {
	private @Nullable AbstractInsnNode node;

	public AbstractInsnNodeIterator(@Nullable AbstractInsnNode start) {
		this.node = start;
	}

	public AbstractInsnNodeIterator copy() {
		return new AbstractInsnNodeIterator(this.node);
	}

	/** Copies state from another instance. */
	public void set(AbstractInsnNodeIterator other) {
		this.node = other.node;
	}

	public AbstractInsnNode next() {
		AbstractInsnNode current = this.node;
		while (current != null && !Redirect.isNodeFunctional(current))
			current = current.getNext();
		if (current == null)
			throw new NoSuchElementException();
		this.node = current.getNext();
		return current;
	}
}
