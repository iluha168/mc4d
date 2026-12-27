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
	private static final String API_BlockPos4 = API + "core/BlockPos4";
	private static final String API_Containers4 = API + "world/Containers4";
	private static final String API_Shapes4 = API + "world/phys/shapes/Shapes4";
	private static final String API_ColorResolver4 = API + "world/level/ColorResolver4";

	private static final Expression cast_double = opcode(Opcodes.I2D);
	private static final Expression zero = opcode(Opcodes.DCONST_0);
	private static final Expression add_half = sequence(constant(0.5), opcode(Opcodes.DADD));
	private static final Expression add_one_int = sequence(opcode(Opcodes.ICONST_1), opcode(Opcodes.IADD));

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

	private static Expression nextDouble(Expression random) {
		return sequence(random, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextDouble", "()D"));
	}
	private static Expression nextDouble_minus_half(Expression random) {
		return sequence(nextDouble(random), constant(0.5), opcode(Opcodes.DSUB));
	}
	private static Expression nextDouble_plus_one(Expression random) {
		return sequence(nextDouble(random), opcode(Opcodes.DCONST_1), opcode(Opcodes.DADD));
	}

	private static Expression nextFloat_minus1to1(Expression random) {
		return sequence(
			random, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextFloat", "()F"),
			opcode(Opcodes.FCONST_2), opcode(Opcodes.FMUL), opcode(Opcodes.FCONST_1), opcode(Opcodes.FSUB), opcode(Opcodes.F2D)
		);
	}

	private static Expression nextGaussian(Expression random) {
		return sequence(random, invoke(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextGaussian", "()D"));
	}
	private static Expression nextGaussian_0_02(Expression random) {
		return sequence(nextGaussian(random), constant(0.02), opcode(Opcodes.DMUL));
	}
	private static Expression nextGaussian_0_005(Expression random) {
		return sequence(nextGaussian(random), constant(0.005), opcode(Opcodes.DMUL));
	}

	/** Arguments that should be added without a doubt, always, everywhere. */
	private static final ImmutableList<Supplier<Expression>> ALWAYS_4D_PATTERNS = ImmutableList.of(
		// pos.getX(), pos.getY(), pos.getZ()
		compose(pos -> sequence(
			Vec3i_getX(pos), cast_double,
			Vec3i_getY(pos), cast_double,
			Vec3i_getZ(pos), cast_double,
			insert(Vec3i_getW(pos), cast_double)
		), ExpressionBuilder::anchor),
		// pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5
		compose(pos -> sequence(
			Vec3i_getX(pos), cast_double, add_half,
			Vec3i_getY(pos), cast_double, add_half,
			Vec3i_getZ(pos), cast_double, add_half,
			insert(Vec3i_getW(pos), cast_double, add_half)
		), ExpressionBuilder::anchor),
		// pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
		compose(pos -> sequence(
			Vec3i_getX(pos), add_one_int, cast_double,
			Vec3i_getY(pos), add_one_int, cast_double,
			Vec3i_getZ(pos), add_one_int, cast_double,
			insert(Vec3i_getW(pos), add_one_int, cast_double)
		), ExpressionBuilder::anchor),
		// mob.getX(), mob.getY(), mob.getZ()
		compose(mob -> sequence(Entity_getX(mob), Entity_getY(mob), Entity_getZ(mob), insert(Entity_getW(mob))), ExpressionBuilder::anchor),
		// mob.getX(), mob.getEyeY(), mob.getZ()
		compose(mob -> sequence(Entity_getX(mob), Entity_getEyeY(mob), Entity_getZ(mob), insert(Entity_getW(mob))), ExpressionBuilder::anchor),
		// 0.0, 0.0, 0.0
		() -> sequence(zero, zero, zero, insert(zero)),
		// random.nextDouble(), random.nextDouble(), random.nextDouble()
		compose(random -> sequence(nextDouble(random), nextDouble(random), nextDouble(random), insert(nextDouble(random))), ExpressionBuilder::anchor),
		// random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5
		compose(random -> sequence(nextDouble_minus_half(random), nextDouble_minus_half(random), nextDouble_minus_half(random), insert(nextDouble_minus_half(random))), ExpressionBuilder::anchor),
		// random.nextDouble() - 0.5, random.nextDouble() + 1.0, random.nextDouble() - 0.5
		compose(random -> sequence(nextDouble_minus_half(random), nextDouble_plus_one(random), nextDouble_minus_half(random), insert(nextDouble_minus_half(random))), ExpressionBuilder::anchor),
		// random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F
		compose(random -> sequence(nextFloat_minus1to1(random), nextFloat_minus1to1(random), nextFloat_minus1to1(random), insert(nextFloat_minus1to1(random))), ExpressionBuilder::anchor),
		// random.nextGaussian(), random.nextGaussian(), random.nextGaussian()
		compose(random -> sequence(nextGaussian(random), nextGaussian(random), nextGaussian(random), insert(nextGaussian(random))), ExpressionBuilder::anchor),
		// random.nextGaussian() * 0.02, random.nextGaussian() * 0.02, random.nextGaussian() * 0.02
		compose(random -> sequence(nextGaussian_0_02(random), nextGaussian_0_02(random), nextGaussian_0_02(random), insert(nextGaussian_0_02(random))), ExpressionBuilder::anchor),
		// random.nextGaussian() * 0.005, random.nextGaussian() * 0.005, random.nextGaussian() * 0.005
		compose(random -> sequence(nextGaussian_0_005(random), nextGaussian_0_005(random), nextGaussian_0_005(random), insert(nextGaussian_0_005(random))), ExpressionBuilder::anchor)
	);

	/**
	 * {@link #ALWAYS_4D_PATTERNS} plus arguments where the receiver is sometimes 3D.
	 * This is basically only Vec3/Vec4 and AABB/AABB4, 3D counterparts of which are used in rendering.
	 */
	private static final ImmutableList<Supplier<Expression>> SOMETIMES_4D_PATTERNS = concat(ALWAYS_4D_PATTERNS, ImmutableList.of(
		// pos.x, pos.y, pos.z
		compose(pos -> sequence(Vec3_x(pos), Vec3_y(pos), Vec3_z(pos), insert(Vec4_w(pos))), ExpressionBuilder::anchor),
		// pos.x + 0.5, pos.y + 0.5, pos.z + 0.5
		compose(pos -> sequence(
			Vec3_x(pos), add_half,
			Vec3_y(pos), add_half,
			Vec3_z(pos), add_half,
			insert(Vec4_w(pos), add_half)
		), ExpressionBuilder::anchor),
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
			Vec3i_getX(pos), cast_double,
			Vec3i_getZ(pos), cast_double,
			insert(Vec3i_getW(pos), cast_double)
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
		// new Vec3(x, y, z) -> new Vec4(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/phys/Vec3", "<init>", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKESPECIAL, API_Vec4, "<init>", "(DDDD)V"),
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
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientLevel", "playLocalSound", "(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientLevel", "playLocalSound", "(DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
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
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"),
			Map.of(1, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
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
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;III)I"),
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
