package com.iluha168.mc4d.coremod;

import net.neoforged.neoforgespi.transformation.ClassProcessor;
import net.neoforged.neoforgespi.transformation.ClassProcessorIds;
import net.neoforged.neoforgespi.transformation.ProcessorName;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.Set;

/**
 * Transforms EVERY method of EVERY class.
 */
abstract class BaseGlobalClassProcessor implements ClassProcessor {
	private final String name;

	BaseGlobalClassProcessor(String name) {
		this.name = name;
	}

	@Override
	public ProcessorName name() {
		return new ProcessorName("mc4d", this.name);
	}

	@Override
	public Set<ProcessorName> runsBefore() {
		// We want mixins to fail, if someone writes an injection the coremod already covers.
		return Set.of(ClassProcessorIds.MIXIN);
	}

	@Override
	public boolean handlesClass(SelectionContext context) {
		return true;
	}

	@Override
	public ComputeFlags processClass(TransformationContext context) {
		ComputeFlags flags = ComputeFlags.NO_REWRITE;
		final ClassNode classNode = context.node();
		for (final MethodNode method : classNode.methods)
			flags = flags.max(this.processMethod(classNode, method));
		return flags;
	}

	abstract public ComputeFlags processMethod(ClassNode classNode, MethodNode method);
}
