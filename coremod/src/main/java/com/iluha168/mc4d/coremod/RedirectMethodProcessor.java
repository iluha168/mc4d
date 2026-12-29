package com.iluha168.mc4d.coremod;

import com.iluha168.mc4d.coremod.expression.Redirect;
import com.iluha168.mc4d.coremod.util.BytecodeReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.BasicInterpreter;

import static com.iluha168.mc4d.coremod.patches.PatchesMC4D.REDIRECTIONS;

/**
 * Like a @Redirect Mixin, applied on EVERY single class, EVERY method, and does some pattern matching.
 * <p>
 * If only vanilla had not been writing `obj.x obj.y obj.z` everywhere `obj.pos` works, grrr.
 */
public class RedirectMethodProcessor extends BaseGlobalClassProcessor {
	public RedirectMethodProcessor() {
		super("redirect_method_processor");
	}

	@Override
	public void link(LinkContext context) {
		BytecodeReader.link(context.bytecodeProvider());
	}

	@Override
	public ComputeFlags processMethod(ClassNode classNode, MethodNode method) {
		ComputeFlags flags = ComputeFlags.NO_REWRITE;
		for (final AbstractInsnNode node : method.instructions) {
			if (!(node instanceof MethodInsnNode call)) continue;
			for (final Redirect redirect : REDIRECTIONS) {
				try {
					if (!redirect.apply(classNode, method, call)) continue;
				} catch (Throwable error) {
					throw new RuntimeException(
						"Hi from MC4D! Please open an issue on our tracker. " +
							"Method " + classNode.name + "." + method.name + method.desc + " has failed our coremod ASM transformation, " +
							"at the call to " + call.owner + "." + call.name + call.desc,
						error
					);
				}
				flags = ComputeFlags.COMPUTE_FRAMES;
				break;
			}
		}
		if (flags != ComputeFlags.NO_REWRITE) {
			try {
				new Analyzer<>(new BasicInterpreter()).analyzeAndComputeMaxs(classNode.name, method);
			} catch (AnalyzerException error) {
				throw new RuntimeException(
					"Hi from MC4D! Please open an issue on our tracker. " +
						"We modified method " + classNode.name + "." + method.name + method.desc + " and produced invalid bytecode",
					error
				);
			}
		}
		return flags;
	}
}
