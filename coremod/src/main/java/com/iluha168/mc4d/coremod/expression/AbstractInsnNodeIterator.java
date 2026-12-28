package com.iluha168.mc4d.coremod.expression;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.tree.AbstractInsnNode;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** A position in the bytecode. */
public final class AbstractInsnNodeIterator {
	private @Nullable AbstractInsnNode node;

	/** In order, every instruction at the beginning of an argument and then the call itself. */
	private final List<@Nullable AbstractInsnNode> boundaries;

	public AbstractInsnNodeIterator(@Nullable AbstractInsnNode start, List<@Nullable AbstractInsnNode> boundaries) {
		this.node = start;
		this.boundaries = boundaries;
	}

	public AbstractInsnNodeIterator copy() {
		return new AbstractInsnNodeIterator(this.node, this.boundaries);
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

	/**
	 * Skips an entire argument.
	 * {@return the nodes for computing the argument value}
	 */
	public List<AbstractInsnNode> nextArgument() {
		final List<AbstractInsnNode> argument = new ArrayList<>();
		AbstractInsnNode current = this.next();
		if (!this.boundaries.contains(current)) return argument;
		argument.add(current);
		for (current = current.getNext(); !this.boundaries.contains(current); current = current.getNext())
			argument.add(current);
		this.node = current;
		return argument;
	}
}
