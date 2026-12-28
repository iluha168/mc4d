package com.iluha168.mc4d.coremod.patches;

import com.iluha168.mc4d.coremod.expression.Expression;
import com.iluha168.mc4d.coremod.expression.Redirect;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.MethodInsnNode;

import java.util.List;
import java.util.Map;

import static com.iluha168.mc4d.coremod.expression.ExpressionBuilder.*;

public class PatchesMC4D {
	private static final String API = "com/iluha168/mc4d/api/net/minecraft/";
	private static final String API_Vec4 = API + "world/phys/Vec4";
	private static final String API_AABB4 = API + "world/phys/AABB4";
	private static final String API_Vec4i = API + "core/Vec4i";
	private static final String API_Direction4 = API + "core/Direction4";
	private static final String API_BlockPos4 = API + "core/BlockPos4";
	private static final String API_SectionPos4 = API + "core/SectionPos4";
	private static final String API_ChunkPos4 = API + "world/level/ChunkPos4";
	private static final String API_Containers4 = API + "world/Containers4";
	private static final String API_Shapes4 = API + "world/phys/shapes/Shapes4";
	private static final String API_ClientboundSoundPacket4 = API + "network/protocol/game/ClientboundSoundPacket4";
	private static final String API_ColorResolver4 = API + "world/level/ColorResolver4";
	private static final String API_Particle4 = API + "client/particle/Particle4";

	private static Expression optional_offset_int_to_double(Expression offset) {
		return or(
			sequence(opcodeCastIntToDouble, offset, or(opcodeAddDouble, opcodeSubDouble)), // (double) ? +- offset
			sequence(offset, or(opcodeAddInt, opcodeSubInt), opcodeCastIntToDouble), // (double) (? +- offset)
			opcodeCastIntToDouble // (double) ?
		);
	}

	private static Expression Vec3i_getX(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getX", "()I"));
	}
	private static Expression Vec3i_getZ(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getZ", "()I"));
	}
	private static Expression Vec3i_getW(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getW", "()I"));
	}

	private static Expression ChunkPos_x(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/ChunkPos", "x", "()I"));
	}
	private static Expression ChunkPos_z(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/ChunkPos", "z", "()I"));
	}
	private static Expression ChunkPos_w(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/ChunkPos", "w", "()I"));
	}

	private static Expression ChunkPos_getRegionX(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/ChunkPos", "getRegionX", "()I"));
	}
	private static Expression ChunkPos_getRegionZ(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/ChunkPos", "getRegionZ", "()I"));
	}
	private static Expression ChunkPos_getRegionW(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/ChunkPos", "getRegionW", "()I"));
	}

	private static Expression SectionPos_x(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/SectionPos", "x", "()I"));
	}
	private static Expression SectionPos_z(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/SectionPos", "z", "()I"));
	}
	private static Expression SectionPos_w(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/SectionPos", "w", "()I"));
	}

	private static Expression SectionPos_x_unpack(Expression node) {
		return sequence(node, invoke(Opcodes.INVOKESTATIC, "net/minecraft/core/SectionPos", "x", "(J)I"));
	}
	private static Expression SectionPos_z_unpack(Expression node) {
		return sequence(node, invoke(Opcodes.INVOKESTATIC, "net/minecraft/core/SectionPos", "z", "(J)I"));
	}
	private static Expression SectionPos4_w_unpack(Expression node) {
		return sequence(node, invoke(Opcodes.INVOKESTATIC, API_SectionPos4, "w", "(J)I", true));
	}
	private static Expression SectionPos_blockToSectionCoord(Expression coord) {
		return sequence(coord, invoke(Opcodes.INVOKESTATIC, "net/minecraft/core/SectionPos", "blockToSectionCoord", "(I)I"));
	}

	private static Expression BlockPos_getX_unpack(Expression node) {
		return sequence(node, invoke(Opcodes.INVOKESTATIC, "net/minecraft/core/BlockPos", "getX", "(J)I"));
	}
	private static Expression BlockPos_getZ_unpack(Expression node) {
		return sequence(node, invoke(Opcodes.INVOKESTATIC, "net/minecraft/core/BlockPos", "getZ", "(J)I"));
	}
	private static Expression BlockPos4_getW_unpack(Expression node) {
		return sequence(node, invoke(Opcodes.INVOKESTATIC, API_BlockPos4, "getW", "(J)I", true));
	}

	private static Expression Entity_getX(Expression entity) {
		return sequence(entity, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getX", "()D"));
	}
	private static Expression Entity_getZ(Expression entity) {
		return sequence(entity, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getZ", "()D"));
	}
	private static Expression Entity_getW(Expression entity) {
		return sequence(entity, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getW", "()D"));
	}

	private static Expression Vec3_x(Expression pos) {
		return sequence(pos, getField("net/minecraft/world/phys/Vec3", "x", "D"));
	}
	private static Expression Vec3_z(Expression pos) {
		return sequence(pos, getField("net/minecraft/world/phys/Vec3", "z", "D"));
	}
	private static Expression Vec4_w(Expression pos) {
		return sequence(pos, cast(API_Vec4), getField(API_Vec4, "w", "D"));
	}

	private static Expression Vec3_X(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "x", "()D"));
	}
	private static Expression Vec3_Z(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "z", "()D"));
	}

	private static Expression AABB_minX(Expression box) {
		return sequence(box, getField("net/minecraft/world/phys/AABB", "minX", "D"));
	}
	private static Expression AABB_minY(Expression box) {
		return sequence(box, getField("net/minecraft/world/phys/AABB", "minY", "D"));
	}
	private static Expression AABB_minZ(Expression box) {
		return sequence(box, getField("net/minecraft/world/phys/AABB", "minZ", "D"));
	}
	private static Expression AABB4_minW(Expression box) {
		return sequence(box, cast(API_AABB4), getField(API_AABB4, "minW", "D"));
	}

	private static Expression AABB_maxX(Expression box) {
		return sequence(box, getField("net/minecraft/world/phys/AABB", "maxX", "D"));
	}
	private static Expression AABB_maxY(Expression box) {
		return sequence(box, getField("net/minecraft/world/phys/AABB", "maxY", "D"));
	}
	private static Expression AABB_maxZ(Expression box) {
		return sequence(box, getField("net/minecraft/world/phys/AABB", "maxZ", "D"));
	}
	private static Expression AABB4_maxW(Expression box) {
		return sequence(box, cast(API_AABB4), getField(API_AABB4, "maxW", "D"));
	}

	private static Expression ClientboundSoundPacket_getX(Expression packet) {
		return sequence(packet, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/network/protocol/game/ClientboundSoundPacket", "getX", "()D"));
	}
	private static Expression ClientboundSoundPacket_getY(Expression packet) {
		return sequence(packet, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/network/protocol/game/ClientboundSoundPacket", "getY", "()D"));
	}
	private static Expression ClientboundSoundPacket_getZ(Expression packet) {
		return sequence(packet, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/network/protocol/game/ClientboundSoundPacket", "getZ", "()D"));
	}
	private static Expression ClientboundSoundPacket4_getW(Expression packet) {
		return sequence(packet, invoke(Opcodes.INVOKEINTERFACE, API_ClientboundSoundPacket4, "getW", "()D"));
	}

	private static Expression Particle_x(Expression particle) {
		return sequence(particle, getField("net/minecraft/client/particle/Particle", "x", "D"));
	}
	private static Expression Particle_y(Expression particle) {
		return sequence(particle, getField("net/minecraft/client/particle/Particle", "y", "D"));
	}
	private static Expression Particle_z(Expression particle) {
		return sequence(particle, getField("net/minecraft/client/particle/Particle", "z", "D"));
	}
	private static Expression Particle4_w(Expression particle) {
		return sequence(particle, invoke(Opcodes.INVOKEINTERFACE, API_Particle4, "w", "()D"));
	}

	private static Expression Direction_getStepX(Expression direction) {
		return sequence(direction, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Direction", "getStepX", "()I"));
	}
	private static Expression Direction_getStepZ(Expression direction) {
		return sequence(direction, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Direction", "getStepZ", "()I"));
	}
	private static Expression Direction4_getStepW(Expression direction) {
		return sequence(direction, invoke(Opcodes.INVOKEINTERFACE, API_Direction4, "getStepW", "()I"));
	}

	private static Expression RandomSource_nextInt(Expression random, Expression bound) {
		return sequence(random, bound, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextInt", "(I)I"));
	}
	private static Expression RandomSource_nextDouble(Expression random) {
		return sequence(random, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextDouble", "()D"));
	}
	private static Expression RandomSource_nextFloat(Expression random) {
		return sequence(random, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextFloat", "()F"));
	}
	private static Expression RandomSource_nextGaussian(Expression random) {
		return sequence(random, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextGaussian", "()D"));
	}

	/** x, any Y, z */
	private static Expression anyY(Expression x, Expression z, Expression w) {
		return sequence(x, argument(), z, insert(w));
	}
	/** x, z */
	private static Expression horizontal(Expression x, Expression z, Expression w) {
		return sequence(x, z, insert(w));
	}

	/** Arguments that should be added without a doubt, always, everywhere. */
	private static final Expression ALWAYS_4D_PATTERNS;

	/**
	 * {@link #ALWAYS_4D_PATTERNS} plus arguments where the receiver is sometimes 3D.
	 * This is basically only Vec3/Vec4 and AABB/AABB4, 3D counterparts of which are used in rendering.
	 */
	private static final Expression SOMETIMES_4D_PATTERNS;

	/** For when the method accepts horizontal dimensions only. */
	private static final Expression HORIZONTAL_PATTERNS;

	static {
		// These anchors must match the same bytecode in any variant.
		final Expression anchor1 = anchor();
		final Expression anchor2 = anchor();
		final Expression anchorC1 = anchorConstant();
		final Expression anchorC2 = anchorConstant();

		final Expression intToDoubleWithConstantOffset = optional_offset_int_to_double(anchorC1);
		final Expression intToDoubleOptional = optional(opcodeCastIntToDouble);
		final Expression posSign = optional(opcodeNegInt);
		final Expression directionScale = optional(sequence(anchorC1, opcodeMulInt));
		final Expression nextIntOffset = sequence(RandomSource_nextInt(anchor1, anchorC1), anchorC2, or(opcodeAddInt, opcodeSubInt));
		final Expression nextIntDifference = sequence(RandomSource_nextInt(anchor1, anchorC1), RandomSource_nextInt(anchor1, anchorC1), opcodeSubInt);
		final Expression nextDouble = RandomSource_nextDouble(anchor1);
		final Expression nextDoubleOffset = sequence(nextDouble, anchorC1, or(opcodeAddDouble, opcodeSubDouble));
		final Expression nextFloatScaled = sequence(
			RandomSource_nextFloat(anchor1),
			anchorC1, or(opcodeMulFloat, opcodeDivFloat),
			anchorC2, or(opcodeAddFloat, opcodeSubFloat),
			opcodeCastFloatToDouble
		);
		final Expression nextGaussianScaled = sequence(
			RandomSource_nextGaussian(anchor1),
			optional(sequence(anchorC1, or(opcodeMulDouble, opcodeDivDouble)))
		);

		final Expression scalar = optional(or(
			sequence(anchorC1, or(opcodeAddDouble, opcodeSubDouble, opcodeMulDouble, opcodeDivDouble)), // +-*/ constant
			sequence(anchor2, optional(opcodeCastFloatToDouble), or(opcodeMulDouble, opcodeDivDouble)) // */ variable
		));

		final Expression sameHorizontal = or(
			anchorC1, // constant size
			nextIntOffset, // random.nextInt(bound) +- offset
			nextIntDifference // random.nextInt(bound) - random.nextInt(bound)
		);
		final Expression sameEverywhere = or(
			nextDouble, // random.nextDouble()
			nextFloatScaled, // random.nextFloat() */ scale +- offset
			nextGaussianScaled // random.nextGaussian() [*/ scale]
		);

		ALWAYS_4D_PATTERNS = or(
			// pos.getX() [+- offset], any Y, pos.getZ() [+- offset]
			anyY(
				sequence(Vec3i_getX(anchor1), intToDoubleWithConstantOffset),
				sequence(Vec3i_getZ(anchor1), intToDoubleWithConstantOffset),
				sequence(Vec3i_getW(anchor1), intToDoubleWithConstantOffset)
			),
			// +-pos.getX(), any Y, +-pos.getZ()
			sequence(Vec3i_getX(anchor1), posSign, argument(), Vec3i_getZ(anchor1), posSign, insert(Vec3i_getW(anchor1), posSign)),
			// direction.getStepX() * scale, any Y, direction.getStepZ() * scale
			sequence(
				Direction_getStepX(anchor1), directionScale,
				argument(),
				Direction_getStepZ(anchor1), directionScale,
				insert(Direction4_getStepW(anchor1), directionScale)
			),
			// chunkPos.x(), any Y, chunkPos.z()
			anyY(ChunkPos_x(anchor1), ChunkPos_z(anchor1), ChunkPos_w(anchor1)),
			// sectionPos.x(), any Y, sectionPos.z()
			anyY(SectionPos_x(anchor1), SectionPos_z(anchor1), SectionPos_w(anchor1)),
			// SectionPos.x(node), any Y, SectionPos.z(node)
			anyY(SectionPos_x_unpack(anchor1), SectionPos_z_unpack(anchor1), SectionPos4_w_unpack(anchor1)),
			// SectionPos.blockToSectionCoord(pos.getX()), any Y, SectionPos.blockToSectionCoord(pos.getZ())
			anyY(
				SectionPos_blockToSectionCoord(Vec3i_getX(anchor1)),
				SectionPos_blockToSectionCoord(Vec3i_getZ(anchor1)),
				SectionPos_blockToSectionCoord(Vec3i_getW(anchor1))
			),
			// SectionPos.blockToSectionCoord(BlockPos.getX(node)), any Y, SectionPos.blockToSectionCoord(BlockPos.getZ(node))
			anyY(
				SectionPos_blockToSectionCoord(BlockPos_getX_unpack(anchor1)),
				SectionPos_blockToSectionCoord(BlockPos_getZ_unpack(anchor1)),
				SectionPos_blockToSectionCoord(BlockPos4_getW_unpack(anchor1))
			),
			// mob.getX(), any Y, mob.getZ()
			anyY(Entity_getX(anchor1), Entity_getZ(anchor1), Entity_getW(anchor1)),
			// packet.getX(), packet.getY(), packet.getZ()
			sequence(
				ClientboundSoundPacket_getX(anchor1), ClientboundSoundPacket_getY(anchor1), ClientboundSoundPacket_getZ(anchor1),
				insert(ClientboundSoundPacket4_getW(anchor1))
			),
			// particle.x, particle.y, particle.z
			sequence(Particle_x(anchor1), Particle_y(anchor1), Particle_z(anchor1), insert(Particle4_w(anchor1))),
			// same, any Y, same
			sequence(sameHorizontal, argument(), sameHorizontal, insert(sameHorizontal)),
			// same, same, same
			sequence(sameEverywhere, sameEverywhere, sameEverywhere, insert(sameEverywhere)),
			// random.nextDouble() +- offset, random.nextDouble() +- offsetY, random.nextDouble() +- offset
			sequence(
				nextDoubleOffset,
				nextDouble, constant(), or(opcodeAddDouble, opcodeSubDouble),
				nextDoubleOffset,
				insert(nextDoubleOffset)
			)
		);

		SOMETIMES_4D_PATTERNS = or(
			ALWAYS_4D_PATTERNS,
			// pos.x [+-*/ modifier], any Y, pos.z [+-*/ modifier]
			anyY(
				sequence(Vec3_x(anchor1), scalar),
				sequence(Vec3_z(anchor1), scalar),
				sequence(Vec4_w(anchor1), scalar)
			),
			// pos.x(), any Y, pos.z()
			anyY(Vec3_X(anchor1), Vec3_Z(anchor1), Vec4_w(anchor1)),
			// mob.getX() + delta.x, any Y, mob.getZ() + delta.z
			anyY(
				sequence(Entity_getX(anchor1), Vec3_x(anchor2), opcodeAddDouble),
				sequence(Entity_getZ(anchor1), Vec3_z(anchor2), opcodeAddDouble),
				sequence(Entity_getW(anchor1), Vec4_w(anchor2), opcodeAddDouble)
			),
			// box.minX, box.minY, box.minZ
			sequence(AABB_minX(anchor1), AABB_minY(anchor1), AABB_minZ(anchor1), insert(AABB4_minW(anchor1))),
			// box.maxX, box.maxY, box.maxZ
			sequence(AABB_maxX(anchor1), AABB_maxY(anchor1), AABB_maxZ(anchor1), insert(AABB4_maxW(anchor1)))
		);

		HORIZONTAL_PATTERNS = or(
			// [(double)] pos.getX(), [(double)] pos.getZ()
			horizontal(
				sequence(Vec3i_getX(anchor1), intToDoubleOptional),
				sequence(Vec3i_getZ(anchor1), intToDoubleOptional),
				sequence(Vec3i_getW(anchor1), intToDoubleOptional)
			),
			// SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())
			horizontal(
				SectionPos_blockToSectionCoord(Vec3i_getX(anchor1)),
				SectionPos_blockToSectionCoord(Vec3i_getZ(anchor1)),
				SectionPos_blockToSectionCoord(Vec3i_getW(anchor1))
			),
			// chunkPos.x(), chunkPos.z()
			horizontal(ChunkPos_x(anchor1), ChunkPos_z(anchor1), ChunkPos_w(anchor1)),
			// chunkPos.getRegionX(), chunkPos.getRegionZ()
			horizontal(ChunkPos_getRegionX(anchor1), ChunkPos_getRegionZ(anchor1), ChunkPos_getRegionW(anchor1)),
			// sectionPos.x(), sectionPos.z()
			horizontal(SectionPos_x(anchor1), SectionPos_z(anchor1), SectionPos_w(anchor1)),
			// SectionPos.x(node), SectionPos.z(node)
			horizontal(SectionPos_x_unpack(anchor1), SectionPos_z_unpack(anchor1), SectionPos4_w_unpack(anchor1))
		);
	}

	/**
	 * Can match multiple patterns in the same invoke!
	 * So stuff like (minX, minY, minZ, maxX, maxY, maxZ) has 2 matches, and 2 new arguments would be added at once.
	 * You do have to specify the index of the first argument though, for each group, in the Map.
	 */
	public static final List<Redirect> REDIRECTIONS = List.of(
		// new AABB(pos) -> new AABB4(pos)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/phys/AABB", "<init>", "(Lnet/minecraft/core/BlockPos;)V"),
			new MethodInsnNode(Opcodes.INVOKESPECIAL, API_AABB4, "<init>", "(Lnet/minecraft/core/BlockPos;)V"),
			Map.of()
		),
		// new AABB(x0, y0, z0, x1, y1, z1) -> new AABB4(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/phys/AABB", "<init>", "(DDDDDD)V"),
			new MethodInsnNode(Opcodes.INVOKESPECIAL, API_AABB4, "<init>", "(DDDDDDDD)V"),
			Map.of(0, ALWAYS_4D_PATTERNS, 3, ALWAYS_4D_PATTERNS)
		),
		// box.contract(x, y, z) -> AABB4.contract(box, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/AABB", "contract", "(DDD)Lnet/minecraft/world/phys/AABB;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_AABB4, "contract", "(Lnet/minecraft/world/phys/AABB;DDDD)Lnet/minecraft/world/phys/AABB;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// box.expandTowards(x, y, z) -> AABB4.expandTowards(box, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/AABB", "expandTowards", "(DDD)Lnet/minecraft/world/phys/AABB;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_AABB4, "expandTowards", "(Lnet/minecraft/world/phys/AABB;DDDD)Lnet/minecraft/world/phys/AABB;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// box.inflate(x, y, z) -> AABB4.inflate(box, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/AABB", "inflate", "(DDD)Lnet/minecraft/world/phys/AABB;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_AABB4, "inflate", "(Lnet/minecraft/world/phys/AABB;DDDD)Lnet/minecraft/world/phys/AABB;"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// box.move(x, y, z) -> AABB4.move(box, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/AABB", "move", "(DDD)Lnet/minecraft/world/phys/AABB;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_AABB4, "move", "(Lnet/minecraft/world/phys/AABB;DDDD)Lnet/minecraft/world/phys/AABB;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// box.contains(x, y, z) -> AABB4.contains(box, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/AABB", "contains", "(DDD)Z"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_AABB4, "contains", "(Lnet/minecraft/world/phys/AABB;DDDD)Z"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// box.deflate(x, y, z) -> AABB4.deflate(box, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/AABB", "deflate", "(DDD)Lnet/minecraft/world/phys/AABB;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_AABB4, "deflate", "(Lnet/minecraft/world/phys/AABB;DDDD)Lnet/minecraft/world/phys/AABB;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// AABB.ofSize(center, x, y, z) -> AABB4.ofSize(center, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/phys/AABB", "ofSize", "(Lnet/minecraft/world/phys/Vec3;DDD)Lnet/minecraft/world/phys/AABB;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_AABB4, "ofSize", "(Lnet/minecraft/world/phys/Vec3;DDDD)Lnet/minecraft/world/phys/AABB;"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		// new Vec3(x, y, z) -> new Vec4(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/phys/Vec3", "<init>", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKESPECIAL, API_Vec4, "<init>", "(DDDD)V"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// Vec3.atLowerCornerWithOffset(pos, x, y, z) -> Vec4.atLowerCornerWithOffset(pos, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/phys/Vec3", "atLowerCornerWithOffset", "(Lnet/minecraft/core/Vec3i;DDD)Lnet/minecraft/world/phys/Vec3;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Vec4, "atLowerCornerWithOffset", "(Lnet/minecraft/core/Vec3i;DDDD)Lcom/iluha168/mc4d/api/net/minecraft/world/phys/Vec4;"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		// vec.subtract(x, y, z) -> Vec4.subtract(vec, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "subtract", "(DDD)Lnet/minecraft/world/phys/Vec3;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Vec4, "subtract", "(Lnet/minecraft/world/phys/Vec3;DDDD)Lnet/minecraft/world/phys/Vec3;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// vec.add(x, y, z) -> Vec4.add(vec, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "add", "(DDD)Lnet/minecraft/world/phys/Vec3;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Vec4, "add", "(Lnet/minecraft/world/phys/Vec3;DDDD)Lnet/minecraft/world/phys/Vec3;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// vec.multiply(x, y, z) -> Vec4.multiply(vec, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "multiply", "(DDD)Lnet/minecraft/world/phys/Vec3;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Vec4, "multiply", "(Lnet/minecraft/world/phys/Vec3;DDDD)Lnet/minecraft/world/phys/Vec3;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// new Vec3i(x, y, z) -> Vec4i.from(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/core/Vec3i", "<init>", "(III)V"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Vec4i, "from", "(IIII)Lnet/minecraft/core/Vec3i;", true),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// pos.offset(x, y, z) -> pos.offset(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/BlockPos", "offset", "(III)Lnet/minecraft/core/BlockPos;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/BlockPos", "offset", "(IIII)Lnet/minecraft/core/BlockPos;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// BlockPos.containing(x, y, z) -> BlockPos4.containing(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/BlockPos", "containing", "(DDD)Lnet/minecraft/core/BlockPos;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_BlockPos4, "containing", "(DDDD)Lnet/minecraft/core/BlockPos;", true),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// SectionPos.asLong(x, y, z) -> SectionPos4.asLong(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/SectionPos", "asLong", "(III)J"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_SectionPos4, "asLong", "(IIII)J", true),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// ChunkPos.pack(x, z) -> ChunkPos4.pack(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/level/ChunkPos", "pack", "(II)J"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_ChunkPos4, "pack", "(III)J", true),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// entity.setPos(x, y, z) -> entity.setPos(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "setPos", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "setPos", "(DDDD)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// entity.setDeltaMovement(x, y, z) -> entity.setDeltaMovement(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "setDeltaMovement", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "setDeltaMovement", "(DDDD)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// entity.addDeltaMovement(x, y, z) -> entity.addDeltaMovement(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "addDeltaMovement", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "addDeltaMovement", "(DDDD)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// Shapes.create(x0, y0, z0, x1, y1, z1) -> Shapes4.create(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/phys/shapes/Shapes", "create", "(DDDDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Shapes4, "create", "(DDDDDDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			Map.of(0, SOMETIMES_4D_PATTERNS, 3, SOMETIMES_4D_PATTERNS)
		),
		// playLocalSound(x, y, z, ...) -> playLocalSound(x, y, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playLocalSound", "(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playLocalSound", "(DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// playSound(except, x, y, z, ...) -> playSound(except, x, y, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FF)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		// playSeededSound(except, x, y, z, ...) -> playSeededSound(except, x, y, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSeededSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSeededSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		// addParticle(particle, x, y, z, xd, yd, zd) -> addParticle(particle, x, y, z, w, xd, yd, zd, wd)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "addParticle", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "addParticle", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDDDDD)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS, 4, SOMETIMES_4D_PATTERNS)
		),
		// sendParticles(particle, x, y, z, count, xDist, yDist, zDist, speed) -> sendParticles(particle, x, y, z, w, count, xDist, yDist, zDist, wDist, speed)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "sendParticles", "(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "sendParticles", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDIDDDDD)I"),
			Map.of(1, SOMETIMES_4D_PATTERNS, 5, SOMETIMES_4D_PATTERNS)
		),
		// Containers.dropItemStack(level, x, y, z, item) -> Containers4.dropItemStack(level, x, y, z, w, item)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/Containers", "dropItemStack", "(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Containers4, "dropItemStack", "(Lnet/minecraft/world/level/Level;DDDDLnet/minecraft/world/item/ItemStack;)V", true),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		// locationPredicate.matches(level, x, y, z) -> locationPredicate.matches(level, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/advancements/predicates/LocationPredicate", "matches", "(Lnet/minecraft/server/level/ServerLevel;DDD)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/advancements/predicates/LocationPredicate", "matches", "(Lnet/minecraft/server/level/ServerLevel;DDDD)Z"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		// distancePredicate.matches(x0, y0, z0, x1, y1, z1) -> distancePredicate.matches(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/advancements/predicates/DistancePredicate", "matches", "(DDDDDD)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/advancements/predicates/DistancePredicate", "matches", "(DDDDDDDD)Z"),
			Map.of(0, SOMETIMES_4D_PATTERNS, 3, SOMETIMES_4D_PATTERNS)
		),
		// getHeight(type, x, z) -> getHeight(type, x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;III)I"),
			Map.of(1, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;III)I"),
			Map.of(1, HORIZONTAL_PATTERNS)
		),
		// colorResolver.getColor(biome, x, z) -> colorResolver.getColor(biome, x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/ColorResolver", "getColor", "(Lnet/minecraft/world/level/biome/Biome;DD)I"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, API_ColorResolver4, "getColor", "(Lnet/minecraft/world/level/biome/Biome;DDD)I"),
			Map.of(1, HORIZONTAL_PATTERNS)
		)
	);
}
