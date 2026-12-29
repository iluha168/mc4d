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
	private static final String API_SoundInstance4 = API + "client/resources/sounds/SoundInstance4";
	private static final String API_Block4 = API + "world/level/block/Block4";
	private static final String API_ItemEntity4 = API + "world/entity/item/ItemEntity4";
	private static final String API_Mth4 = API + "util/Mth4";
	private static final String API_CrashReportUtil4 = API + "CrashReportUtil4";
	private static final String API_RespawnData4 = API + "world/level/storage/LevelData4$RespawnData";
	private static final String API_BlockUtil4 = API + "util/BlockUtil4";
	private static final String API_ChunkSource4 = API + "world/level/chunk/ChunkSource4";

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

	private static Expression Mth_floor(Expression value) {
		return sequence(value, invoke(Opcodes.INVOKESTATIC, "net/minecraft/util/Mth", "floor", "(D)I"));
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

	private static Expression ChunkPos_getX_unpack(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKESTATIC, "net/minecraft/world/level/ChunkPos", "getX", "(J)I"));
	}
	private static Expression ChunkPos_getZ_unpack(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKESTATIC, "net/minecraft/world/level/ChunkPos", "getZ", "(J)I"));
	}
	private static Expression ChunkPos4_getW_unpack(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKESTATIC, API_ChunkPos4, "getW", "(J)I", true));
	}

	private static Expression SectionPos_sectionRelative(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKESTATIC, "net/minecraft/core/SectionPos", "sectionRelative", "(I)I"));
	}

	private static Expression Entity_getBbWidth(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getBbWidth", "()F"));
	}
	private static Expression Entity_getYRot(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getYRot", "()F"));
	}
	private static Expression Entity_getXRot(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getXRot", "()F"));
	}
	private static Expression Entity_getWRot(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getWRot", "()F"));
	}
	private static Expression Entity_getVRot(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getVRot", "()F"));
	}

	private static Expression Particle_xd(Expression it) {
		return sequence(it, getField("net/minecraft/client/particle/Particle", "xd", "D"));
	}
	private static Expression Particle_yd(Expression it) {
		return sequence(it, getField("net/minecraft/client/particle/Particle", "yd", "D"));
	}
	private static Expression Particle_zd(Expression it) {
		return sequence(it, getField("net/minecraft/client/particle/Particle", "zd", "D"));
	}
	private static Expression Particle4_wd(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEINTERFACE, API_Particle4, "wd", "()D"));
	}

	private static Expression SoundInstance_getX(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/client/resources/sounds/SoundInstance", "getX", "()D"));
	}
	private static Expression SoundInstance_getY(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/client/resources/sounds/SoundInstance", "getY", "()D"));
	}
	private static Expression SoundInstance_getZ(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/client/resources/sounds/SoundInstance", "getZ", "()D"));
	}
	private static Expression SoundInstance4_getW(Expression it) {
		return sequence(it, invoke(Opcodes.INVOKEINTERFACE, API_SoundInstance4, "getW", "()D"));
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

	/** Adds wRot, vRot. */
	private static final Expression ROTATION_PATTERNS;

	static {
		// These anchors must match the same bytecode in any variant.
		final Expression anchor1 = anchor();
		final Expression anchor2 = anchor();
		final Expression anchor3 = anchor();
		final Expression anchorC1 = anchorConstant();
		final Expression anchorC2 = anchorConstant();

		final Expression intToDoubleOptional = optional(opcodeCastIntToDouble);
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

		final Expression intScale = sequence(or(anchorC1, anchor3), opcodeMulInt);
		final Expression intScaleOptional = optional(intScale);
		final Expression blockCenter = sequence(opcodeCastIntToDouble, anchorC1, opcodeAddDouble);
		final Expression faceOffset = sequence(opcodeCastIntToDouble, anchorC2, opcodeMulDouble, opcodeAddDouble);

		final Expression scalar = optional(or(
			sequence(anchorC1, or(opcodeAddDouble, opcodeSubDouble, opcodeMulDouble, opcodeDivDouble)), // +-*/ constant
			sequence(anchor2, optional(opcodeCastFloatToDouble), or(opcodeMulDouble, opcodeDivDouble)) // */ variable
		));

		final Expression sameHorizontal = or(
			anchorC1, // constant size
			nextIntOffset, // random.nextInt(bound) +- offset
			nextIntDifference, // random.nextInt(bound) - random.nextInt(bound)
			sequence(Entity_getBbWidth(anchor1), opcodeCastFloatToDouble), // (double) entity.getBbWidth()
			sequence(anchor1, optional(opcodeNegInt), optional(or(opcodeCastIntToDouble, opcodeCastFloatToDouble))) // +-variable
		);
		final Expression sameEverywhere = or(
			nextDouble, // random.nextDouble()
			nextFloatScaled, // random.nextFloat() */ scale +- offset
			nextGaussianScaled // random.nextGaussian() [*/ scale]
		);
		final Expression blockPosOffset = or(
			sequence(opcodeCastIntToDouble, RandomSource_nextDouble(anchor2), opcodeAddDouble), // (double)? + random.nextDouble()
			optional_offset_int_to_double(anchorC1), // (double)? [+- constant]
			opcodeNegInt, // -?,
			NOOP
		);

		ALWAYS_4D_PATTERNS = or(
			// +-pos.getX() [+- offset], any Y, +-pos.getZ() [+- offset]
			anyY(
				sequence(Vec3i_getX(anchor1), blockPosOffset),
				sequence(Vec3i_getZ(anchor1), blockPosOffset),
				sequence(Vec3i_getW(anchor1), blockPosOffset)
			),
			// pos.getX() + direction.getStepX() [* scale], any Y, pos.getZ() + direction.getStepZ() [* scale]
			anyY(
				sequence(Vec3i_getX(anchor1), Direction_getStepX(anchor2), intScaleOptional, opcodeAddInt),
				sequence(Vec3i_getZ(anchor1), Direction_getStepZ(anchor2), intScaleOptional, opcodeAddInt),
				sequence(Vec3i_getW(anchor1), Direction4_getStepW(anchor2), intScaleOptional, opcodeAddInt)
			),
			// pos.getX() + offset.getX(), any Y, pos.getZ() + offset.getZ()
			anyY(
				sequence(Vec3i_getX(anchor1), Vec3i_getX(anchor2), opcodeAddInt),
				sequence(Vec3i_getZ(anchor1), Vec3i_getZ(anchor2), opcodeAddInt),
				sequence(Vec3i_getW(anchor1), Vec3i_getW(anchor2), opcodeAddInt)
			),
			// pos.getX() * scale, any Y, pos.getZ() * scale
			anyY(
				sequence(Vec3i_getX(anchor1), intScale),
				sequence(Vec3i_getZ(anchor1), intScale),
				sequence(Vec3i_getW(anchor1), intScale)
			),
			// pos.getX() + center + direction.getStepX() * scale, any Y, pos.getZ() + center + direction.getStepZ() * scale
			anyY(
				sequence(Vec3i_getX(anchor1), blockCenter, Direction_getStepX(anchor2), faceOffset),
				sequence(Vec3i_getZ(anchor1), blockCenter, Direction_getStepZ(anchor2), faceOffset),
				sequence(Vec3i_getW(anchor1), blockCenter, Direction4_getStepW(anchor2), faceOffset)
			),
			// Mth.floor(pos.x) + offset, any Y, Mth.floor(pos.z) + offset
			anyY(
				sequence(Mth_floor(Vec3_x(anchor1)), blockCenter),
				sequence(Mth_floor(Vec3_z(anchor1)), blockCenter),
				sequence(Mth_floor(Vec4_w(anchor1)), blockCenter)
			),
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
			// SectionPos.sectionRelative(BlockPos.getX(node)), any Y, SectionPos.sectionRelative(BlockPos.getZ(node))
			anyY(
				SectionPos_sectionRelative(BlockPos_getX_unpack(anchor1)),
				SectionPos_sectionRelative(BlockPos_getZ_unpack(anchor1)),
				SectionPos_sectionRelative(BlockPos4_getW_unpack(anchor1))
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
			// particle.xd, particle.yd, particle.zd
			sequence(Particle_xd(anchor1), Particle_yd(anchor1), Particle_zd(anchor1), insert(Particle4_wd(anchor1))),
			// sound.getX(), sound.getY(), sound.getZ()
			sequence(
				SoundInstance_getX(anchor1), SoundInstance_getY(anchor1), SoundInstance_getZ(anchor1),
				insert(SoundInstance4_getW(anchor1))
			),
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
			horizontal(SectionPos_x_unpack(anchor1), SectionPos_z_unpack(anchor1), SectionPos4_w_unpack(anchor1)),
			// ChunkPos.getX(chunk), ChunkPos.getZ(chunk)
			horizontal(ChunkPos_getX_unpack(anchor1), ChunkPos_getZ_unpack(anchor1), ChunkPos4_getW_unpack(anchor1)),
			// mob.getX(), mob.getZ()
			horizontal(Entity_getX(anchor1), Entity_getZ(anchor1), Entity_getW(anchor1))
		);

		ROTATION_PATTERNS = or(
			// mob.getYRot(), mob.getXRot()
			sequence(Entity_getYRot(anchor1), Entity_getXRot(anchor1), insert(Entity_getWRot(anchor1), Entity_getVRot(anchor1))),
			// constant, constant
			sequence(anchorC1, anchorC2, insert(anchorC2, anchorC1))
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
		// new Vec3(pos) -> new Vec4(pos)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/phys/Vec3", "<init>", "(Lnet/minecraft/core/Vec3i;)V"),
			new MethodInsnNode(Opcodes.INVOKESPECIAL, API_Vec4, "<init>", "(Lnet/minecraft/core/Vec3i;)V"),
			Map.of()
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
		// BlockPos.offset(node, x, y, z) -> BlockPos4.offset(node, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/BlockPos", "offset", "(JIII)J"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_BlockPos4, "offset", "(JIIII)J", true),
			Map.of(1, ALWAYS_4D_PATTERNS)
		),
		// BlockPos.asLong(x, y, z) -> BlockPos4.asLong(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/BlockPos", "asLong", "(III)J"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_BlockPos4, "asLong", "(IIII)J", true),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// BlockPos.withinBoxByManhattanDistance(origin, x, y, z) -> BlockPos4.withinBoxByManhattanDistance(origin, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/BlockPos", "withinBoxByManhattanDistance", "(Lnet/minecraft/core/BlockPos;III)Ljava/lang/Iterable;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_BlockPos4, "withinBoxByManhattanDistance", "(Lnet/minecraft/core/BlockPos;IIII)Ljava/lang/Iterable;", true),
			Map.of(1, ALWAYS_4D_PATTERNS)
		),
		// BlockUtil.packDifferenceInPosition(pos, testPos, x, y, z) -> BlockUtil4.packDifferenceInPosition(pos, testPos, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/util/BlockUtil", "packDifferenceInPosition", "(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;III)I"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_BlockUtil4, "packDifferenceInPosition", "(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;IIII)I", true),
			Map.of(2, ALWAYS_4D_PATTERNS)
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
		// entity.teleportRelative(x, y, z) -> entity.teleportRelative(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "teleportRelative", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "teleportRelative", "(DDDD)V"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// entity.moveTowardsClosestSpace(x, y, z) -> entity.moveTowardsClosestSpace(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "moveTowardsClosestSpace", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "moveTowardsClosestSpace", "(DDDD)V"),
			Map.of(0, ALWAYS_4D_PATTERNS)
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
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "sendParticles", "(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDDLnet/minecraft/network/protocol/game/ClientboundLevelParticlesPacket$RandomizationType;)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "sendParticles", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDIDDDDDLnet/minecraft/network/protocol/game/ClientboundLevelParticlesPacket$RandomizationType;)I"),
			Map.of(1, SOMETIMES_4D_PATTERNS, 5, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "sendParticles", "(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/particles/ParticleOptions;ZZDDDIDDDD)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "sendParticles", "(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/particles/ParticleOptions;ZZDDDDIDDDDD)Z"),
			Map.of(4, SOMETIMES_4D_PATTERNS, 8, SOMETIMES_4D_PATTERNS)
		),
		// Containers.dropContents(level, x, y, z, container) -> Containers.dropContents(level, x, y, z, w, container)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/Containers", "dropContents", "(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/Container;)V"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/Containers", "dropContents", "(Lnet/minecraft/world/level/Level;DDDDLnet/minecraft/world/Container;)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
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
		),
		// Block.box(x0, y0, z0, x1, y1, z1) -> Block4.box(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/level/block/Block", "box", "(DDDDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Block4, "box", "(DDDDDDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;", true),
			Map.of(0, ALWAYS_4D_PATTERNS, 3, ALWAYS_4D_PATTERNS)
		),
		// Block.cube(x, y, z) -> Block4.cube(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/level/block/Block", "cube", "(DDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Block4, "cube", "(DDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;", true),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// Shapes.box(x0, y0, z0, x1, y1, z1) -> Shapes4.box(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/phys/shapes/Shapes", "box", "(DDDDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Shapes4, "box", "(DDDDDDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			Map.of(0, SOMETIMES_4D_PATTERNS, 3, SOMETIMES_4D_PATTERNS)
		),
		// shape.move(x, y, z) -> shape.move(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/shapes/VoxelShape", "move", "(DDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/shapes/VoxelShape", "move", "(DDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// new ItemEntity(level, x, y, z, item) -> ItemEntity4.from(level, x, y, z, w, item)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/entity/item/ItemEntity", "<init>", "(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_ItemEntity4, "from", "(Lnet/minecraft/world/level/Level;DDDDLnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/item/ItemEntity;", true),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		// new BlockPos(x, y, z) -> BlockPos4.from(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/core/BlockPos", "<init>", "(III)V"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_BlockPos4, "from", "(IIII)Lnet/minecraft/core/BlockPos;", true),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// mutable.set(x, y, z) -> mutable.set(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/BlockPos$MutableBlockPos", "set", "(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/BlockPos$MutableBlockPos", "set", "(IIII)Lnet/minecraft/core/BlockPos$MutableBlockPos;"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// BlockPos.betweenClosedStream(x0, y0, z0, x1, y1, z1) -> BlockPos4.betweenClosedStream(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/BlockPos", "betweenClosedStream", "(IIIIII)Ljava/util/stream/Stream;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_BlockPos4, "betweenClosedStream", "(IIIIIIII)Ljava/util/stream/Stream;", true),
			Map.of(0, ALWAYS_4D_PATTERNS, 3, ALWAYS_4D_PATTERNS)
		),
		// vec.offset(x, y, z) -> vec.offset(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "offset", "(III)Lnet/minecraft/core/Vec3i;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "offset", "(IIII)Lnet/minecraft/core/Vec3i;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// SectionPos.of(x, y, z) -> SectionPos4.of(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/SectionPos", "of", "(III)Lnet/minecraft/core/SectionPos;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_SectionPos4, "of", "(IIII)Lnet/minecraft/core/SectionPos;", true),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// SectionPos.getZeroNode(x, z) -> SectionPos4.getZeroNode(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/SectionPos", "getZeroNode", "(II)J"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_SectionPos4, "getZeroNode", "(III)J", true),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// Direction.getApproximateNearest(x, y, z) -> Direction4.getApproximateNearest(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/Direction", "getApproximateNearest", "(DDD)Lnet/minecraft/core/Direction;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Direction4, "getApproximateNearest", "(DDDD)Lnet/minecraft/core/Direction;", true),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// Mth.getSeed(x, y, z) -> Mth4.getSeed(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/util/Mth", "getSeed", "(III)J"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Mth4, "getSeed", "(IIII)J", true),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// CrashReportUtil.formatLocation(level, x, y, z) -> CrashReportUtil4.formatLocation(level, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/CrashReportUtil", "formatLocation", "(Lnet/minecraft/world/level/LevelHeightAccessor;III)Ljava/lang/String;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_CrashReportUtil4, "formatLocation", "(Lnet/minecraft/world/level/LevelHeightAccessor;IIII)Ljava/lang/String;", true),
			Map.of(1, ALWAYS_4D_PATTERNS)
		),
		// vec.distanceToSqr(x, y, z) -> Vec4.distanceToSqr(vec, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "distanceToSqr", "(DDD)D"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Vec4, "distanceToSqr", "(Lnet/minecraft/world/phys/Vec3;DDDD)D"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// box.inflatedBy(x, y, z) -> box.inflatedBy(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/levelgen/structure/BoundingBox", "inflatedBy", "(III)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/levelgen/structure/BoundingBox", "inflatedBy", "(IIII)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// box.move(x, y, z) -> box.move(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/levelgen/structure/BoundingBox", "move", "(III)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/levelgen/structure/BoundingBox", "move", "(IIII)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// box.isInside(x, y, z) -> box.isInside(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/levelgen/structure/BoundingBox", "isInside", "(III)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/levelgen/structure/BoundingBox", "isInside", "(IIII)Z"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// randomFactory.at(x, y, z) -> randomFactory.at(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/levelgen/PositionalRandomFactory", "at", "(III)Lnet/minecraft/util/RandomSource;"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/levelgen/PositionalRandomFactory", "at", "(IIII)Lnet/minecraft/util/RandomSource;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// entity.push(x, y, z) -> entity.push(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "push", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "push", "(DDDD)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// entity.snapTo(x, y, z) -> entity.snapTo(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "snapTo", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "snapTo", "(DDDD)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// entity.snapTo(x, y, z, yRot, xRot) -> entity.snapTo(x, y, z, w, yRot, xRot, wRot, vRot)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "snapTo", "(DDDFF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "snapTo", "(DDDDFFFF)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS, 3, ROTATION_PATTERNS)
		),
		// entity.absSnapTo(x, y, z) -> entity.absSnapTo(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "absSnapTo", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "absSnapTo", "(DDDD)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// entity.absSnapTo(x, y, z, yRot, xRot) -> entity.absSnapTo(x, y, z, w, yRot, xRot, wRot, vRot)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "absSnapTo", "(DDDFF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "absSnapTo", "(DDDDFFFF)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS, 3, ROTATION_PATTERNS)
		),
		// entity.setRot(yRot, xRot) -> entity.setRot(yRot, xRot, wRot, vRot)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "setRot", "(FF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "setRot", "(FFFF)V"),
			Map.of(0, ROTATION_PATTERNS)
		),
		// performTeleport(source, victim, level, x, y, z, relatives, yRot, xRot, lookAt) -> performTeleport(source, victim, level, x, y, z, w, relatives, yRot, xRot, wRot, vRot, lookAt)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/server/commands/TeleportCommand", "performTeleport", "(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FFLnet/minecraft/server/commands/LookAt;)V"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/server/commands/TeleportCommand", "performTeleport", "(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;DDDDLjava/util/Set;FFFFLnet/minecraft/server/commands/LookAt;)V"),
			Map.of(3, SOMETIMES_4D_PATTERNS, 7, ROTATION_PATTERNS)
		),
		// connection.teleport(x, y, z, yRot, xRot) -> connection.teleport(x, y, z, w, yRot, xRot, wRot, vRot)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/network/ServerGamePacketListenerImpl", "teleport", "(DDDFF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/network/ServerGamePacketListenerImpl", "teleport", "(DDDDFFFF)V"),
			Map.of(0, SOMETIMES_4D_PATTERNS, 3, ROTATION_PATTERNS)
		),
		// RespawnData.of(dimension, pos, yaw, pitch) -> LevelData4.RespawnData.of(dimension, pos, yaw, pitch, wRot, vRot)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/level/storage/LevelData$RespawnData", "of", "(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/BlockPos;FF)Lnet/minecraft/world/level/storage/LevelData$RespawnData;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_RespawnData4, "of", "(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/BlockPos;FFFF)Lnet/minecraft/world/level/storage/LevelData$RespawnData;", true),
			Map.of(2, ROTATION_PATTERNS)
		),
		// entityType.getSpawnAABB(x, y, z) -> entityType.getSpawnAABB(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/EntityType", "getSpawnAABB", "(DDD)Lnet/minecraft/world/phys/AABB;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/EntityType", "getSpawnAABB", "(DDDD)Lcom/iluha168/mc4d/api/net/minecraft/world/phys/AABB4;"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// playerList.broadcast(except, x, y, z, ...) -> playerList.broadcast(except, x, y, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/players/PlayerList", "broadcast", "(Lnet/minecraft/world/entity/player/Player;DDDDLnet/minecraft/resources/ResourceKey;Lnet/minecraft/network/protocol/Packet;)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/players/PlayerList", "broadcast", "(Lnet/minecraft/world/entity/player/Player;DDDDDLnet/minecraft/resources/ResourceKey;Lnet/minecraft/network/protocol/Packet;)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		// addAlwaysVisibleParticle(particle, x, y, z, xd, yd, zd) -> addAlwaysVisibleParticle(particle, x, y, z, w, xd, yd, zd, wd)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "addAlwaysVisibleParticle", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "addAlwaysVisibleParticle", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDDDDD)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS, 4, SOMETIMES_4D_PATTERNS)
		),
		// particle.move(x, y, z) -> particle.move(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/particle/Particle", "move", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/particle/Particle", "move", "(DDDD)V"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// getNearestPlayer(x, y, z, ...) -> getNearestPlayer(x, y, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/EntityGetter", "getNearestPlayer", "(DDDDZ)Lnet/minecraft/world/entity/player/Player;"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/EntityGetter", "getNearestPlayer", "(DDDDDZ)Lnet/minecraft/world/entity/player/Player;"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// hasNearbyAlivePlayer(x, y, z, range) -> hasNearbyAlivePlayer(x, y, z, w, range)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/EntityGetter", "hasNearbyAlivePlayer", "(DDDD)Z"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/EntityGetter", "hasNearbyAlivePlayer", "(DDDDD)Z"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getNearestPlayer", "(DDDDZ)Lnet/minecraft/world/entity/player/Player;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getNearestPlayer", "(DDDDDZ)Lnet/minecraft/world/entity/player/Player;"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "hasNearbyAlivePlayer", "(DDDD)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "hasNearbyAlivePlayer", "(DDDDD)Z"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// findFreePosition(source, allowedCenters, preferredCenter, x, y, z) -> findFreePosition(source, allowedCenters, preferredCenter, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "findFreePosition", "(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/Vec3;DDD)Ljava/util/Optional;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "findFreePosition", "(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/Vec3;DDDD)Ljava/util/Optional;"),
			Map.of(3, SOMETIMES_4D_PATTERNS)
		),
		// getChunk(x, z, ...) -> getChunk(x, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "getChunk", "(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "getChunk", "(IIILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "getChunk", "(II)Lnet/minecraft/world/level/chunk/ChunkAccess;"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "getChunk", "(III)Lnet/minecraft/world/level/chunk/ChunkAccess;"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// hasChunksAt(x0, y0, z0, x1, y1, z1) -> hasChunksAt(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "hasChunksAt", "(IIIIII)Z"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "hasChunksAt", "(IIIIIIII)Z"),
			Map.of(0, ALWAYS_4D_PATTERNS, 3, ALWAYS_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "hasChunksAt", "(IIIIII)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "hasChunksAt", "(IIIIIIII)Z"),
			Map.of(0, ALWAYS_4D_PATTERNS, 3, ALWAYS_4D_PATTERNS)
		),
		// hasChunk(x, z) -> hasChunk(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "hasChunk", "(II)Z"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "hasChunk", "(III)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// hasChunkAt(x, z) -> hasChunkAt(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "hasChunkAt", "(II)Z"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "hasChunkAt", "(III)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getChunk", "(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getChunk", "(IIILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getChunk", "(II)Lnet/minecraft/world/level/chunk/LevelChunk;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getChunk", "(III)Lnet/minecraft/world/level/chunk/LevelChunk;"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "hasChunk", "(II)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "hasChunk", "(III)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "hasChunkAt", "(II)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "hasChunkAt", "(III)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// chunkSource.hasChunk(x, z) -> chunkSource.hasChunk(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/chunk/ChunkSource", "hasChunk", "(II)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/chunk/ChunkSource", "hasChunk", "(III)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// chunkSource.getChunkForLighting(x, z) -> chunkSource.getChunkForLighting(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/chunk/ChunkSource", "getChunkForLighting", "(II)Lnet/minecraft/world/level/chunk/LightChunk;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/chunk/ChunkSource", "getChunkForLighting", "(III)Lnet/minecraft/world/level/chunk/LightChunk;"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/chunk/LightChunkGetter", "getChunkForLighting", "(II)Lnet/minecraft/world/level/chunk/LightChunk;"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, API_ChunkSource4, "getChunkForLighting", "(III)Lnet/minecraft/world/level/chunk/LightChunk;"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// storage.inRange(x, z) -> storage.inRange(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientChunkCache$Storage", "inRange", "(II)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientChunkCache$Storage", "inRange", "(III)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// storage.getIndex(x, z) -> storage.getIndex(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientChunkCache$Storage", "getIndex", "(II)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientChunkCache$Storage", "getIndex", "(III)I"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// region.getSection(x, y, z) -> region.getSection(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/renderer/chunk/RenderSectionRegion", "getSection", "(III)Lnet/minecraft/client/renderer/chunk/SectionCopy;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/renderer/chunk/RenderSectionRegion", "getSection", "(IIII)Lnet/minecraft/client/renderer/chunk/SectionCopy;"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// lightEngine.addTask(x, z, ...) -> lightEngine.addTask(x, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ThreadedLevelLightEngine", "addTask", "(IILnet/minecraft/server/level/ThreadedLevelLightEngine$TaskType;Ljava/lang/Runnable;)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ThreadedLevelLightEngine", "addTask", "(IIILnet/minecraft/server/level/ThreadedLevelLightEngine$TaskType;Ljava/lang/Runnable;)V"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ThreadedLevelLightEngine", "addTask", "(IILjava/util/function/IntSupplier;Lnet/minecraft/server/level/ThreadedLevelLightEngine$TaskType;Ljava/lang/Runnable;)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ThreadedLevelLightEngine", "addTask", "(IIILjava/util/function/IntSupplier;Lnet/minecraft/server/level/ThreadedLevelLightEngine$TaskType;Ljava/lang/Runnable;)V"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// level.setChunkForced(x, z, forced) -> level.setChunkForced(x, z, w, forced)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "setChunkForced", "(IIZ)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "setChunkForced", "(IIIZ)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// worldBorder.isWithinBounds(x, z) -> worldBorder.isWithinBounds4(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/border/WorldBorder", "isWithinBounds", "(DD)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/border/WorldBorder", "isWithinBounds4", "(DDD)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// worldBorder.clampToBounds(x, y, z) -> worldBorder.clampToBounds(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/border/WorldBorder", "clampToBounds", "(DDD)Lnet/minecraft/core/BlockPos;"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/border/WorldBorder", "clampToBounds", "(DDDD)Lnet/minecraft/core/BlockPos;"),
			Map.of(0, SOMETIMES_4D_PATTERNS)
		),
		// worldBorder.getDistanceToBorder(x, z) -> worldBorder.getDistanceToBorder(x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/border/WorldBorder", "getDistanceToBorder", "(DD)D"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/border/WorldBorder", "getDistanceToBorder", "(DDD)D"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// worldBorder.isInsideCloseToBorder(x, z, box) -> worldBorder.isInsideCloseToBorder(x, z, w, box)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/border/WorldBorder", "isInsideCloseToBorder", "(DDLnet/minecraft/world/phys/AABB;)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/border/WorldBorder", "isInsideCloseToBorder", "(DDDLnet/minecraft/world/phys/AABB;)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// noBorderCollision(x, z, box) -> noBorderCollision(x, z, w, box)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/CollisionGetter", "noBorderCollision", "(DDLnet/minecraft/world/phys/AABB;)Z"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/CollisionGetter", "noBorderCollision", "(DDDLnet/minecraft/world/phys/AABB;)Z"),
			Map.of(0, HORIZONTAL_PATTERNS)
		),
		// dataLayer.get(x, y, z) -> dataLayer.get(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/chunk/DataLayer", "get", "(III)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/chunk/DataLayer", "get", "(IIII)I"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		),
		// dataLayer.set(x, y, z, value) -> dataLayer.set(x, y, z, w, value)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/chunk/DataLayer", "set", "(IIII)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/chunk/DataLayer", "set", "(IIIII)V"),
			Map.of(0, ALWAYS_4D_PATTERNS)
		)
	);
}
