package com.iluha168.mc4d.coremod.patches;

import com.google.common.collect.ImmutableList;
import com.iluha168.mc4d.coremod.expression.Expression;
import com.iluha168.mc4d.coremod.expression.ExpressionBuilder;
import com.iluha168.mc4d.coremod.expression.Redirect;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.MethodInsnNode;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.google.common.base.Suppliers.compose;
import static com.iluha168.mc4d.coremod.expression.ExpressionBuilder.*;
import static com.iluha168.mc4d.coremod.util.Lists.concat;

public class PatchesMC4D {
	private static final String API = "com/iluha168/mc4d/api/net/minecraft/";
	private static final String API_Vec4 = API + "world/phys/Vec4";
	private static final String API_AABB4 = API + "world/phys/AABB4";
	private static final String API_Vec4i = API + "core/Vec4i";
	private static final String API_Direction4 = API + "core/Direction4";
	private static final String API_BlockPos4 = API + "core/BlockPos4";
	private static final String API_Containers4 = API + "world/Containers4";
	private static final String API_Shapes4 = API + "world/phys/shapes/Shapes4";
	private static final String API_ClientboundSoundPacket4 = API + "network/protocol/game/ClientboundSoundPacket4";
	private static final String API_ColorResolver4 = API + "world/level/ColorResolver4";

	private static Expression offset_int_to_double(Expression offset) {
		return or(
			sequence(opcodeCastIntToDouble, offset, or(opcodeAddDouble, opcodeSubDouble)), // (double) ? +- offset
			sequence(offset, or(opcodeAddInt, opcodeSubInt), opcodeCastIntToDouble) // (double) (? +- offset)
		);
	}

	private static Expression Vec3i_getX(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getX", "()I"));
	}
	private static Expression Vec3i_getY(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getY", "()I"));
	}
	private static Expression Vec3i_getZ(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getZ", "()I"));
	}
	private static Expression Vec3i_getW(Expression pos) {
		return sequence(pos, cast("net/minecraft/core/Vec3i"), invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getW", "()I"));
	}

	private static Expression Vec3i_arbitraryY(Expression pos) {
		return or(
			sequence(Vec3i_getY(pos), offset_int_to_double(constant())), // pos.getY() +- offsetY
			sequence(Vec3i_getY(pos), opcodeCastIntToDouble), // pos.getY()
			constant()
		);
	}

	private static Expression Entity_getX(Expression entity) {
		return sequence(entity, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getX", "()D"));
	}
	private static Expression Entity_getY(Expression entity) {
		return sequence(entity, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getY", "()D"));
	}
	private static Expression Entity_getEyeY(Expression entity) {
		return sequence(entity, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getEyeY", "()D"));
	}
	private static Expression Entity_getZ(Expression entity) {
		return sequence(entity, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getZ", "()D"));
	}
	private static Expression Entity_getW(Expression entity) {
		return sequence(entity, cast("net/minecraft/world/entity/Entity"), invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getW", "()D"));
	}

	private static Expression Vec3_x(Expression pos) {
		return sequence(pos, getField("net/minecraft/world/phys/Vec3", "x", "D"));
	}
	private static Expression Vec3_y(Expression pos) {
		return sequence(pos, getField("net/minecraft/world/phys/Vec3", "y", "D"));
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
	private static Expression Vec3_Y(Expression pos) {
		return sequence(pos, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "y", "()D"));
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
		return sequence(packet, cast(API_ClientboundSoundPacket4), invoke(Opcodes.INVOKEINTERFACE, API_ClientboundSoundPacket4, "getW", "()D"));
	}

	private static Expression Direction_getStepX(Expression direction) {
		return sequence(direction, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Direction", "getStepX", "()I"));
	}
	private static Expression Direction_getStepZ(Expression direction) {
		return sequence(direction, invoke(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Direction", "getStepZ", "()I"));
	}
	private static Expression Direction4_getStepW(Expression direction) {
		return sequence(direction, cast(API_Direction4), invoke(Opcodes.INVOKEINTERFACE, API_Direction4, "getStepW", "()I"));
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

	/** Arguments that should be added without a doubt, always, everywhere. */
	private static final ImmutableList<Supplier<Expression>> ALWAYS_4D_PATTERNS = ImmutableList.of(
		// pos.getX(), any Y, pos.getZ()
		compose(pos -> sequence(
			Vec3i_getX(pos), opcodeCastIntToDouble,
			Vec3i_arbitraryY(pos),
			Vec3i_getZ(pos), opcodeCastIntToDouble,
			insert(Vec3i_getW(pos), opcodeCastIntToDouble)
		), ExpressionBuilder::anchor),
		// pos.getX() +- offset, any Y, pos.getZ() +- offset
		() -> {
			final Expression pos = anchor();
			final Expression offset = offset_int_to_double(anchorConstant());
			return sequence(
				Vec3i_getX(pos), offset,
				Vec3i_arbitraryY(pos),
				Vec3i_getZ(pos), offset,
				insert(Vec3i_getW(pos), offset)
			);
		},
		// +-pos.getX(), any Y, +-pos.getZ()
		() -> {
			final Expression pos = anchor();
			final Expression sign = optional(opcodeNegInt);
			return sequence(Vec3i_getX(pos), sign, argument(), Vec3i_getZ(pos), sign, insert(Vec3i_getW(pos), sign));
		},
		// direction.getStepX() * scale, any Y, direction.getStepZ() * scale
		() -> {
			final Expression direction = anchor();
			final Expression scale = optional(sequence(anchorConstant(), opcodeMulInt));
			return sequence(
				Direction_getStepX(direction), scale,
				argument(),
				Direction_getStepZ(direction), scale,
				insert(Direction4_getStepW(direction), scale)
			);
		},
		// mob.getX(), mob.getY/getEyeY(), mob.getZ()
		compose(mob -> sequence(Entity_getX(mob), or(Entity_getY(mob), Entity_getEyeY(mob)), Entity_getZ(mob), insert(Entity_getW(mob))), ExpressionBuilder::anchor),
		// packet.getX(), packet.getY(), packet.getZ()
		compose(packet -> sequence(
			ClientboundSoundPacket_getX(packet), ClientboundSoundPacket_getY(packet), ClientboundSoundPacket_getZ(packet),
			insert(ClientboundSoundPacket4_getW(packet))
		), ExpressionBuilder::anchor),
		// constant size, any Y, constant size
		compose(size -> sequence(size, argument(), size, insert(size)), ExpressionBuilder::anchorConstant),
		// random.nextInt(bound) +- offset, any Y, random.nextInt(bound) +- offset
		() -> {
			final Expression horizontal = sequence(RandomSource_nextInt(anchor(), anchorConstant()), anchorConstant(), or(opcodeAddInt, opcodeSubInt));
			return sequence(horizontal, argument(), horizontal, insert(horizontal));
		},
		// random.nextInt(bound) - random.nextInt(bound), any Y, random.nextInt(bound) - random.nextInt(bound)
		() -> {
			final Expression nextInt = RandomSource_nextInt(anchor(), anchorConstant());
			final Expression horizontal = sequence(nextInt, nextInt, opcodeSubInt);
			return sequence(horizontal, argument(), horizontal, insert(horizontal));
		},
		// random.nextDouble(), random.nextDouble(), random.nextDouble()
		compose(random -> sequence(RandomSource_nextDouble(random), RandomSource_nextDouble(random), RandomSource_nextDouble(random), insert(RandomSource_nextDouble(random))), ExpressionBuilder::anchor),
		// random.nextDouble() +- offset, random.nextDouble() +- offsetY, random.nextDouble() +- offset
		() -> {
			final Expression randomNextDouble = RandomSource_nextDouble(anchor());
			final Expression horizontal = sequence(randomNextDouble, anchorConstant(), or(opcodeAddDouble, opcodeSubDouble));
			return sequence(horizontal, randomNextDouble, constant(), or(opcodeAddDouble, opcodeSubDouble), horizontal, insert(horizontal));
		},
		// random.nextFloat() */ scale +- offset, random.nextFloat() */ scale +- offset, random.nextFloat() */ scale +- offset
		() -> {
			final Expression scaled = sequence(
				RandomSource_nextFloat(anchor()),
				anchorConstant(), or(opcodeMulFloat, opcodeDivFloat),
				anchorConstant(), or(opcodeAddFloat, opcodeSubFloat),
				opcodeCastFloatToDouble
			);
			return sequence(scaled, scaled, scaled, insert(scaled));
		},
		// random.nextGaussian(), random.nextGaussian(), random.nextGaussian()
		compose(random -> sequence(RandomSource_nextGaussian(random), RandomSource_nextGaussian(random), RandomSource_nextGaussian(random), insert(RandomSource_nextGaussian(random))), ExpressionBuilder::anchor),
		// random.nextGaussian() */ scale, random.nextGaussian() */ scale, random.nextGaussian() */ scale
		() -> {
			final Expression gaussian = sequence(RandomSource_nextGaussian(anchor()), anchorConstant(), or(opcodeMulDouble, opcodeDivDouble));
			return sequence(gaussian, gaussian, gaussian, insert(gaussian));
		}
	);

	/**
	 * {@link #ALWAYS_4D_PATTERNS} plus arguments where the receiver is sometimes 3D.
	 * This is basically only Vec3/Vec4 and AABB/AABB4, 3D counterparts of which are used in rendering.
	 */
	private static final ImmutableList<Supplier<Expression>> SOMETIMES_4D_PATTERNS = concat(ALWAYS_4D_PATTERNS, ImmutableList.of(
		// pos.x, pos.y, pos.z
		compose(pos -> sequence(Vec3_x(pos), Vec3_y(pos), Vec3_z(pos), insert(Vec4_w(pos))), ExpressionBuilder::anchor),
		// pos.x + offset, pos.y + offsetY, pos.z + offset
		() -> {
			final Expression pos = anchor();
			final Expression offset = sequence(anchorConstant(), opcodeAddDouble);
			return sequence(
				Vec3_x(pos), offset,
				Vec3_y(pos), constant(), opcodeAddDouble,
				Vec3_z(pos), offset,
				insert(Vec4_w(pos), offset)
			);
		},
		// pos.x(), pos.y(), pos.z()
		compose(pos -> sequence(Vec3_X(pos), Vec3_Y(pos), Vec3_Z(pos), insert(Vec4_w(pos))), ExpressionBuilder::anchor),
		// box.minX, box.minY, box.minZ
		compose(box -> sequence(AABB_minX(box), AABB_minY(box), AABB_minZ(box), insert(AABB4_minW(box))), ExpressionBuilder::anchor),
		// box.maxX, box.maxY, box.maxZ
		compose(box -> sequence(AABB_maxX(box), AABB_maxY(box), AABB_maxZ(box), insert(AABB4_maxW(box))), ExpressionBuilder::anchor)
	));

	/** For when the method accepts horizontal dimensions only. */
	private static final ImmutableList<Supplier<Expression>> HORIZONTAL_PATTERNS = ImmutableList.of(
		// pos.getX(), pos.getZ()
		compose(pos -> sequence(Vec3i_getX(pos), Vec3i_getZ(pos), insert(Vec3i_getW(pos))), ExpressionBuilder::anchor),
		// (double) pos.getX(), (double) pos.getZ()
		compose(pos -> sequence(
			Vec3i_getX(pos), opcodeCastIntToDouble,
			Vec3i_getZ(pos), opcodeCastIntToDouble,
			insert(Vec3i_getW(pos), opcodeCastIntToDouble)
		), ExpressionBuilder::anchor)
	);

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
