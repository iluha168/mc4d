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
	private static final String API_BlockPos4 = API + "core/BlockPos4";
	private static final String API_Containers4 = API + "world/Containers4";
	private static final String API_Shapes4 = API + "world/phys/shapes/Shapes4";
	private static final String API_ColorResolver4 = API + "world/level/ColorResolver4";

	private static final ImmutableList<AbstractInsnNode> cast_double = ImmutableList.of(new InsnNode(Opcodes.I2D));
	private static final ImmutableList<AbstractInsnNode> zero = ImmutableList.of(new InsnNode(Opcodes.DCONST_0));
	private static final ImmutableList<AbstractInsnNode> add_half = ImmutableList.of(new LdcInsnNode(0.5), new InsnNode(Opcodes.DADD));
	private static final ImmutableList<AbstractInsnNode> add_one_int = ImmutableList.of(new InsnNode(Opcodes.ICONST_1), new InsnNode(Opcodes.IADD));

	private static final ImmutableList<AbstractInsnNode> Vec3i_getX = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getX", "()I"));
	private static final ImmutableList<AbstractInsnNode> Vec3i_getY = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getY", "()I"));
	private static final ImmutableList<AbstractInsnNode> Vec3i_getZ = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getZ", "()I"));
	private static final ImmutableList<AbstractInsnNode> Vec3i_getW = ImmutableList.of(SAME_VALUE_ANCHOR, new TypeInsnNode(Opcodes.CHECKCAST, "net/minecraft/core/Vec3i"), new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/core/Vec3i", "getW", "()I"));

	private static final ImmutableList<AbstractInsnNode> Entity_getX = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getX", "()D"));
	private static final ImmutableList<AbstractInsnNode> Entity_getY = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getY", "()D"));
	private static final ImmutableList<AbstractInsnNode> Entity_getZ = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getZ", "()D"));
	private static final ImmutableList<AbstractInsnNode> Entity_getW = ImmutableList.of(SAME_VALUE_ANCHOR, new TypeInsnNode(Opcodes.CHECKCAST, "net/minecraft/world/entity/Entity"), new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getW", "()D"));

	private static final ImmutableList<AbstractInsnNode> Entity_getEyeY = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/entity/Entity", "getEyeY", "()D"));

	private static final ImmutableList<AbstractInsnNode> Vec3_x = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/Vec3", "x", "D"));
	private static final ImmutableList<AbstractInsnNode> Vec3_y = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/Vec3", "y", "D"));
	private static final ImmutableList<AbstractInsnNode> Vec3_z = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/Vec3", "z", "D"));
	private static final ImmutableList<AbstractInsnNode> Vec4_w = ImmutableList.of(SAME_VALUE_ANCHOR, new TypeInsnNode(Opcodes.CHECKCAST, API_Vec4), new FieldInsnNode(Opcodes.GETFIELD, API_Vec4, "w", "D"));

	private static final ImmutableList<AbstractInsnNode> Vec3_X = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "x", "()D"));
	private static final ImmutableList<AbstractInsnNode> Vec3_Y = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "y", "()D"));
	private static final ImmutableList<AbstractInsnNode> Vec3_Z = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/phys/Vec3", "z", "()D"));

	private static final ImmutableList<AbstractInsnNode> AABB_minX = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/AABB", "minX", "D"));
	private static final ImmutableList<AbstractInsnNode> AABB_minY = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/AABB", "minY", "D"));
	private static final ImmutableList<AbstractInsnNode> AABB_minZ = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/AABB", "minZ", "D"));
	private static final ImmutableList<AbstractInsnNode> AABB4_minW = ImmutableList.of(SAME_VALUE_ANCHOR, new TypeInsnNode(Opcodes.CHECKCAST, API_AABB4), new FieldInsnNode(Opcodes.GETFIELD, API_AABB4, "minW", "D"));

	private static final ImmutableList<AbstractInsnNode> AABB_maxX = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/AABB", "maxX", "D"));
	private static final ImmutableList<AbstractInsnNode> AABB_maxY = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/AABB", "maxY", "D"));
	private static final ImmutableList<AbstractInsnNode> AABB_maxZ = ImmutableList.of(SAME_VALUE_ANCHOR, new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/phys/AABB", "maxZ", "D"));
	private static final ImmutableList<AbstractInsnNode> AABB4_maxW = ImmutableList.of(SAME_VALUE_ANCHOR, new TypeInsnNode(Opcodes.CHECKCAST, API_AABB4), new FieldInsnNode(Opcodes.GETFIELD, API_AABB4, "maxW", "D"));

	private static final ImmutableList<AbstractInsnNode> nextDouble = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextDouble", "()D"));
	private static final ImmutableList<AbstractInsnNode> nextDouble_minus_half = concat(nextDouble, ImmutableList.of(new LdcInsnNode(0.5), new InsnNode(Opcodes.DSUB)));
	private static final ImmutableList<AbstractInsnNode> nextDouble_plus_one = concat(nextDouble, ImmutableList.of(new InsnNode(Opcodes.DCONST_1), new InsnNode(Opcodes.DADD)));
	private static final ImmutableList<AbstractInsnNode> nextFloat_minus1to1 = concat(ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextFloat", "()F")), ImmutableList.of(
		new InsnNode(Opcodes.FCONST_2), new InsnNode(Opcodes.FMUL), new InsnNode(Opcodes.FCONST_1), new InsnNode(Opcodes.FSUB), new InsnNode(Opcodes.F2D)
	));
	private static final ImmutableList<AbstractInsnNode> nextGaussian = ImmutableList.of(SAME_VALUE_ANCHOR, new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/util/RandomSource", "nextGaussian", "()D"));
	private static final ImmutableList<AbstractInsnNode> nextGaussian_0_02 = concat(nextGaussian, ImmutableList.of(new LdcInsnNode(0.02), new InsnNode(Opcodes.DMUL)));
	private static final ImmutableList<AbstractInsnNode> nextGaussian_0_005 = concat(nextGaussian, ImmutableList.of(new LdcInsnNode(0.005), new InsnNode(Opcodes.DMUL)));

	/** Arguments that should be added without a doubt, always, everywhere. */
	private static final ImmutableList<ArgumentPattern> ALWAYS_4D_PATTERNS = ImmutableList.of(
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
		// pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
		new ArgumentPattern(
			concat(Vec3i_getX, add_one_int, cast_double, Vec3i_getY, add_one_int, cast_double, Vec3i_getZ, add_one_int, cast_double),
			concat(Vec3i_getW, add_one_int, cast_double)
		),
		// mob.getX(), mob.getY(), mob.getZ()
		new ArgumentPattern(concat(Entity_getX, Entity_getY, Entity_getZ), Entity_getW),
		// mob.getX(), mob.getEyeY(), mob.getZ()
		new ArgumentPattern(concat(Entity_getX, Entity_getEyeY, Entity_getZ), Entity_getW),
		// 0.0, 0.0, 0.0
		new ArgumentPattern(concat(zero, zero, zero), zero),
		// random.nextDouble(), random.nextDouble(), random.nextDouble()
		new ArgumentPattern(concat(nextDouble, nextDouble, nextDouble), nextDouble),
		// random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5
		new ArgumentPattern(concat(nextDouble_minus_half, nextDouble_minus_half, nextDouble_minus_half), nextDouble_minus_half),
		// random.nextDouble() - 0.5, random.nextDouble() + 1.0, random.nextDouble() - 0.5
		new ArgumentPattern(concat(nextDouble_minus_half, nextDouble_plus_one, nextDouble_minus_half), nextDouble_minus_half),
		// random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F
		new ArgumentPattern(concat(nextFloat_minus1to1, nextFloat_minus1to1, nextFloat_minus1to1), nextFloat_minus1to1),
		// random.nextGaussian(), random.nextGaussian(), random.nextGaussian()
		new ArgumentPattern(concat(nextGaussian, nextGaussian, nextGaussian), nextGaussian),
		// random.nextGaussian() * 0.02, random.nextGaussian() * 0.02, random.nextGaussian() * 0.02
		new ArgumentPattern(concat(nextGaussian_0_02, nextGaussian_0_02, nextGaussian_0_02), nextGaussian_0_02),
		// random.nextGaussian() * 0.005, random.nextGaussian() * 0.005, random.nextGaussian() * 0.005
		new ArgumentPattern(concat(nextGaussian_0_005, nextGaussian_0_005, nextGaussian_0_005), nextGaussian_0_005)
	);

	/**
	 * {@link #ALWAYS_4D_PATTERNS} plus arguments where the receiver is sometimes 3D.
	 * This is basically only Vec3/Vec4 and AABB/AABB4, 3D counterparts of which are used in rendering.
	 */
	private static final ImmutableList<ArgumentPattern> SOMETIMES_4D_PATTERNS = concat(ALWAYS_4D_PATTERNS, ImmutableList.of(
		// pos.x, pos.y, pos.z
		new ArgumentPattern(concat(Vec3_x, Vec3_y, Vec3_z), Vec4_w),
		// pos.x + 0.5, pos.y + 0.5, pos.z + 0.5
		new ArgumentPattern(
			concat(Vec3_x, add_half, Vec3_y, add_half, Vec3_z, add_half),
			concat(Vec4_w, add_half)
		),
		// pos.x(), pos.y(), pos.z()
		new ArgumentPattern(concat(Vec3_X, Vec3_Y, Vec3_Z), Vec4_w),
		// box.minX, box.minY, box.minZ
		new ArgumentPattern(concat(AABB_minX, AABB_minY, AABB_minZ), AABB4_minW),
		// box.maxX, box.maxY, box.maxZ
		new ArgumentPattern(concat(AABB_maxX, AABB_maxY, AABB_maxZ), AABB4_maxW)
	));

	/** For when the method accepts horizontal dimensions only. */
	private static final ImmutableList<ArgumentPattern> HORIZONTAL_PATTERNS = ImmutableList.of(
		// pos.getX(), pos.getZ()
		new ArgumentPattern(concat(Vec3i_getX, Vec3i_getZ), Vec3i_getW),
		// (double) pos.getX(), (double) pos.getZ()
		new ArgumentPattern(
			concat(Vec3i_getX, cast_double, Vec3i_getZ, cast_double),
			concat(Vec3i_getW, cast_double)
		)
	);

	/**
	 * Can match multiple {@link ArgumentPattern} in the same invoke!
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
		// new AABB(x0, y0, z0, x1, y1, z1) -> new AABB4(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/phys/AABB", "<init>", "(DDDDDD)V"),
			new MethodInsnNode(Opcodes.INVOKESPECIAL, API_AABB4, "<init>", "(DDDDDDDD)V"),
			Map.of(2, ALWAYS_4D_PATTERNS, 5, ALWAYS_4D_PATTERNS)
		),
		// new Vec3(x, y, z) -> new Vec4(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESPECIAL, "net/minecraft/world/phys/Vec3", "<init>", "(DDD)V"),
			new MethodInsnNode(Opcodes.INVOKESPECIAL, API_Vec4, "<init>", "(DDDD)V"),
			Map.of(2, ALWAYS_4D_PATTERNS)
		),
		// BlockPos.containing(x, y, z) -> BlockPos4.containing(x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/core/BlockPos", "containing", "(DDD)Lnet/minecraft/core/BlockPos;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_BlockPos4, "containing", "(DDDD)Lnet/minecraft/core/BlockPos;", true),
			Map.of(2, SOMETIMES_4D_PATTERNS)
		),
		// Shapes.create(x0, y0, z0, x1, y1, z1) -> Shapes4.create(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/phys/shapes/Shapes", "create", "(DDDDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Shapes4, "create", "(DDDDDDDD)Lnet/minecraft/world/phys/shapes/VoxelShape;"),
			Map.of(2, SOMETIMES_4D_PATTERNS, 5, SOMETIMES_4D_PATTERNS)
		),
		// playLocalSound(x, y, z, ...) -> playLocalSound(x, y, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playLocalSound", "(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playLocalSound", "(DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			Map.of(2, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientLevel", "playLocalSound", "(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/client/multiplayer/ClientLevel", "playLocalSound", "(DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"),
			Map.of(2, SOMETIMES_4D_PATTERNS)
		),
		// playSound(except, x, y, z, ...) -> playSound(except, x, y, z, w, ...)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"),
			Map.of(3, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
			Map.of(3, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;)V"),
			Map.of(3, SOMETIMES_4D_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "playSound", "(Lnet/minecraft/world/entity/Entity;DDDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"),
			Map.of(3, SOMETIMES_4D_PATTERNS)
		),
		// addParticle(particle, x, y, z, xd, yd, zd) -> addParticle(particle, x, y, z, w, xd, yd, zd, wd)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "addParticle", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "addParticle", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDDDDD)V"),
			Map.of(3, SOMETIMES_4D_PATTERNS, 6, SOMETIMES_4D_PATTERNS)
		),
		// sendParticles(particle, x, y, z, count, xDist, yDist, zDist, speed) -> sendParticles(particle, x, y, z, w, count, xDist, yDist, zDist, wDist, speed)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "sendParticles", "(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "sendParticles", "(Lnet/minecraft/core/particles/ParticleOptions;DDDDIDDDDD)I"),
			Map.of(3, SOMETIMES_4D_PATTERNS, 7, SOMETIMES_4D_PATTERNS)
		),
		// Containers.dropItemStack(level, x, y, z, item) -> Containers4.dropItemStack(level, x, y, z, w, item)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/world/Containers", "dropItemStack", "(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V"),
			new MethodInsnNode(Opcodes.INVOKESTATIC, API_Containers4, "dropItemStack", "(Lnet/minecraft/world/level/Level;DDDDLnet/minecraft/world/item/ItemStack;)V", true),
			Map.of(3, SOMETIMES_4D_PATTERNS)
		),
		// locationPredicate.matches(level, x, y, z) -> locationPredicate.matches(level, x, y, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/advancements/predicates/LocationPredicate", "matches", "(Lnet/minecraft/server/level/ServerLevel;DDD)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/advancements/predicates/LocationPredicate", "matches", "(Lnet/minecraft/server/level/ServerLevel;DDDD)Z"),
			Map.of(3, SOMETIMES_4D_PATTERNS)
		),
		// distancePredicate.matches(x0, y0, z0, x1, y1, z1) -> distancePredicate.matches(x0, y0, z0, w0, x1, y1, z1, w1)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/advancements/predicates/DistancePredicate", "matches", "(DDDDDD)Z"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/advancements/predicates/DistancePredicate", "matches", "(DDDDDDDD)Z"),
			Map.of(2, SOMETIMES_4D_PATTERNS, 5, SOMETIMES_4D_PATTERNS)
		),
		// getHeight(type, x, z) -> getHeight(type, x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/LevelReader", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;III)I"),
			Map.of(2, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/world/level/Level", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;III)I"),
			Map.of(2, HORIZONTAL_PATTERNS)
		),
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),
			new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/server/level/ServerLevel", "getHeight", "(Lnet/minecraft/world/level/levelgen/Heightmap$Types;III)I"),
			Map.of(2, HORIZONTAL_PATTERNS)
		),
		// colorResolver.getColor(biome, x, z) -> colorResolver.getColor(biome, x, z, w)
		new Redirect(
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/ColorResolver", "getColor", "(Lnet/minecraft/world/level/biome/Biome;DD)I"),
			new MethodInsnNode(Opcodes.INVOKEINTERFACE, API_ColorResolver4, "getColor", "(Lnet/minecraft/world/level/biome/Biome;DDD)I"),
			Map.of(2, HORIZONTAL_PATTERNS)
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