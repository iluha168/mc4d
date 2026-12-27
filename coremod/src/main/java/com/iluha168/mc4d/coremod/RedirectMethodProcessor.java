package com.iluha168.mc4d.coremod;

import com.google.common.collect.ImmutableList;
import com.iluha168.mc4d.coremod.redirect.ArgumentPattern;
import com.iluha168.mc4d.coremod.redirect.Redirect;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.List;
import java.util.Map;

import static com.iluha168.mc4d.coremod.redirect.ArgumentPattern.SAME_VALUE_ANCHOR;
import static com.iluha168.mc4d.coremod.util.Lists.concat;

/**
 * Like a @Redirect Mixin, applied on EVERY single class, EVERY method, and does some pattern matching.
 * <p>
 * If only vanilla had not been writing `obj.x obj.y obj.z` everywhere `obj.pos` works, grrr.
 */
public class RedirectMethodProcessor extends BaseGlobalClassProcessor {
	// Building blocks
	private static final String API = "com/iluha168/mc4d/api/net/minecraft/";
	private static final String API_Vec4 = API + "world/phys/Vec4";
	private static final String API_AABB4 = API + "world/phys/AABB4";

	private static final ImmutableList<AbstractInsnNode> cast_double = ImmutableList.of(new InsnNode(Opcodes.I2D));
	private static final ImmutableList<AbstractInsnNode> add_half = ImmutableList.of(new LdcInsnNode(0.5), new InsnNode(Opcodes.DADD));

	private static final ImmutableList<AbstractInsnNode> Vec3i_getX = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getX", "()I"));
	private static final ImmutableList<AbstractInsnNode> Vec3i_getY = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getY", "()I"));
	private static final ImmutableList<AbstractInsnNode> Vec3i_getZ = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getZ", "()I"));
	private static final ImmutableList<AbstractInsnNode> Vec3i_getW = ImmutableList.of(
		SAME_VALUE_ANCHOR,
		new TypeInsnNode(Opcodes.CHECKCAST, "net/minecraft/core/Vec3i"),
		new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getW", "()I")
	);

	private static final ImmutableList<AbstractInsnNode> Entity_getX = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getX", "()D"));
	private static final ImmutableList<AbstractInsnNode> Entity_getY = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getY", "()D"));
	private static final ImmutableList<AbstractInsnNode> Entity_getZ = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getZ", "()D"));
	private static final ImmutableList<AbstractInsnNode> Entity_getW = ImmutableList.of(
		SAME_VALUE_ANCHOR,
		new TypeInsnNode(Opcodes.CHECKCAST, "net/minecraft/world/entity/Entity"),
		new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getW", "()D")
	);

	private static final ImmutableList<AbstractInsnNode> Entity_getEyeY = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getEyeY", "()D"));

	private static final ImmutableList<AbstractInsnNode> Vec3_x = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/Vec3", "x", "D"));
	private static final ImmutableList<AbstractInsnNode> Vec3_y = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/Vec3", "y", "D"));
	private static final ImmutableList<AbstractInsnNode> Vec3_z = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/Vec3", "z", "D"));
	private static final ImmutableList<AbstractInsnNode> Vec4_w = ImmutableList.of(
		SAME_VALUE_ANCHOR,
		new TypeInsnNode(Opcodes.CHECKCAST, API_Vec4),
		new FieldInsnNode(Opcodes.GETFIELD, API_Vec4, "w", "D")
	);

	/**
	 * A pattern in a method's arguments, and what argument to add after it.
	 */
	private static final List<ArgumentPattern> ARGUMENT_PATTERNS = List.of(
		// pos.getX(), pos.getY(), pos.getZ()
		new ArgumentPattern(
			concat(Vec3i_getX, cast_double, Vec3i_getY, cast_double, Vec3i_getZ, cast_double),
			concat(Vec3i_getW, cast_double)
		),
		// pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5
		new ArgumentPattern(
			concat(Vec3i_getX, cast_double, add_half, Vec3i_getY, cast_double, add_half, Vec3i_getZ, cast_double, add_half),
			concat(Vec3i_getW, cast_double, add_half)
		),
		// mob.getX(), mob.getY(), mob.getZ()
		new ArgumentPattern(concat(Entity_getX, Entity_getY, Entity_getZ), Entity_getW),
		// mob.getX(), mob.getEyeY(), mob.getZ()
		new ArgumentPattern(concat(Entity_getX, Entity_getEyeY, Entity_getZ), Entity_getW),
		// pos.x, pos.y, pos.z
		new ArgumentPattern(concat(Vec3_x, Vec3_y, Vec3_z), Vec4_w),
		// pos.x + 0.5, pos.y + 0.5, pos.z + 0.5
		new ArgumentPattern(
			concat(Vec3_x, add_half, Vec3_y, add_half, Vec3_z, add_half),
			concat(Vec4_w, add_half)
		)
	);

	/**
	 * Can match multiple {@link #ARGUMENT_PATTERNS} in the same invoke!
	 * So stuff like (minX, minY, minZ, maxX, maxY, maxZ) has 2 matches, and 2 new arguments would be added at once.
	 * You do have to specify the index of the last argument though, for each group, in the Map.
	 */
	private static final List<Redirect> REDIRECTIONS = List.of(
		// new AABB(pos) -> new AABB4(pos)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/phys/AABB", "<init>", "(Lnet/minecraft/core/BlockPos;)V"),
			new MethodInsnNode(Opcodes.INVOKESPECIAL, API_AABB4, "<init>", "(Lnet/minecraft/core/BlockPos;)V"),
			Map.of()
		),
		// playLocalSound(x, y, z, ...) -> playLocalSound(x, y, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playLocalSound", "(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playLocalSound", "(DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			Map.of(2, ARGUMENT_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientLevel", "playLocalSound", "(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientLevel", "playLocalSound", "(DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			Map.of(2, ARGUMENT_PATTERNS)
		)
	);

	public RedirectMethodProcessor() {
		super("redirect_method_processor");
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
		return flags;
	}
}