package com.iluha168.mc4d.mixin.net.minecraft.core;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.SectionPos4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.longs.LongConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.stream.Stream;

@Mixin(SectionPos.class)
abstract class SectionPosMixin implements SectionPos4 {
	@WrapMethod(method = "of(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/SectionPos;")
	private static SectionPos of_blockPos(BlockPos pos, Operation<SectionPos> original) {
		SectionPos sectionPos = original.call(pos);
		sectionPos.setW(SectionPos.blockToSectionCoord(pos.getW()));
		return sectionPos;
	}

	@WrapMethod(method = "of(Lnet/minecraft/world/level/ChunkPos;I)Lnet/minecraft/core/SectionPos;")
	private static SectionPos of_chunkPos(ChunkPos pos, int sectionY, Operation<SectionPos> original) {
		SectionPos sectionPos = original.call(pos, sectionY);
		sectionPos.setW(pos.w());
		return sectionPos;
	}

	@WrapMethod(method = "of(Lnet/minecraft/core/Position;)Lnet/minecraft/core/SectionPos;")
	private static SectionPos of_position(Position pos, Operation<SectionPos> original) {
		SectionPos sectionPos = original.call(pos);
		if (pos instanceof Vec4 pos4) {
			sectionPos.setW(SectionPos.blockToSectionCoord(pos4.w));
		}
		return sectionPos;
	}

	@WrapMethod(method = "of(J)Lnet/minecraft/core/SectionPos;")
	private static SectionPos of_long(long sectionNode, Operation<SectionPos> original) {
		SectionPos sectionPos = original.call(sectionNode);
		sectionPos.setW(SectionPos4.w(sectionNode));
		return sectionPos;
	}

	@Redirect(method = "offset(JLnet/minecraft/core/Direction;)J", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;offset(JIII)J"
	))
	private static long offset(long sectionNode, int stepX, int stepY, int stepZ, @Local(argsOnly = true, name = "offset") Direction offset) {
		final int stepW = offset.getStepW();
		return SectionPos4.offset(sectionNode, stepX, stepY, stepZ, stepW);
	}

	@Overwrite
	public static long offset(long sectionNode, int stepX, int stepY, int stepZ) {
		throw Err4.arguments3("SectionPos4#offset");
	}

	@Expression("? | ?")
	@ModifyExpressionValue(method = "sectionRelativePos", at = @At(
		value = "MIXINEXTRAS:EXPRESSION",
		ordinal = 0
	))
	private static int sectionRelativePos(int original, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		final int w = SectionPos.sectionRelative(pos.getW());
		return (w << SectionPos4.RELATIVE_W_SHIFT) | original;
	}

	@Override
	public int relativeToBlockW(short relative) {
		return this.minBlockW() + SectionPos4.sectionRelativeW(relative);
	}

	@WrapMethod(method = "relativeToBlockPos")
	BlockPos relativeToBlockPos(short relative, Operation<BlockPos> original) {
		BlockPos pos = original.call(relative);
		pos.setW(this.relativeToBlockW(relative));
		return pos;
	}

	@ModifyConstant(method = "x(J)I", constant = @Constant(ordinal = 0))
	private static int x_left(int original) {
		return Long.SIZE - SectionPos4.X_OFFSET - SectionPos4.PACKED_X_LENGTH;
	}
	@ModifyConstant(method = "x(J)I", constant = @Constant(ordinal = 1))
	private static int x_right(int original) {
		return Long.SIZE - SectionPos4.PACKED_X_LENGTH;
	}

	@ModifyConstant(method = "y(J)I", constant = @Constant(ordinal = 0))
	private static int y_left(int original) {
		return Long.SIZE - SectionPos4.Y_OFFSET - SectionPos4.PACKED_Y_LENGTH;
	}
	@ModifyConstant(method = "y(J)I", constant = @Constant(ordinal = 1))
	private static int y_right(int original) {
		return Long.SIZE - SectionPos4.PACKED_Y_LENGTH;
	}

	@ModifyConstant(method = "z(J)I", constant = @Constant(ordinal = 0))
	private static int z_left(int original) {
		return Long.SIZE - SectionPos4.Z_OFFSET - SectionPos4.PACKED_Z_LENGTH;
	}
	@ModifyConstant(method = "z(J)I", constant = @Constant(ordinal = 1))
	private static int z_right(int original) {
		return Long.SIZE - SectionPos4.PACKED_Z_LENGTH;
	}

	@Override
	public int w() {
		return this.getW();
	}

	@Override
	public int minBlockW() {
		return SectionPos.sectionToBlockCoord(this.w());
	}

	@Override
	public int maxBlockW() {
		return SectionPos.sectionToBlockCoord(this.w(), SectionPos.SECTION_MAX_INDEX);
	}

	@Overwrite
	public static long getZeroNode(int x, int z) {
		throw Err4.arguments2("SectionPos4#getZeroNode");
	}

	@ModifyConstant(method = "getZeroNode(J)J", constant = @Constant(longValue = -1048576L))
	private static long getZeroNode(long constant) {
		return ~SectionPos4.PACKED_Y_MASK; // Sets Y bits to zero.
	}

	@WrapMethod(method = "origin")
	BlockPos origin(Operation<BlockPos> original) {
		BlockPos pos = original.call();
		pos.setW(SectionPos.sectionToBlockCoord(this.w()));
		return pos;
	}

	@WrapMethod(method = "chunk")
	ChunkPos chunk(Operation<ChunkPos> original) {
		ChunkPos pos = original.call();
		pos.setW(this.w());
		return pos;
	}

	@Overwrite
	public static long asLong(int x, int y, int z) {
		throw Err4.arguments3("SectionPos4#asLong");
	}

	@Overwrite
	public SectionPos offset(int x, int y, int z) {
		throw Err4.arguments3("SectionPos4#offset");
	}
	@Override
	public @NonNull SectionPos offset(int x, int y, int z, int w) {
		return x == 0 && y == 0 && z == 0 && w == 0
			? (SectionPos) (Object) this
			: SectionPos4.of(this.getX() + x, this.getY() + y, this.getZ() + z, this.getW() + w);
	}

	@Redirect(method = "blocksInside", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;betweenClosedStream(IIIIII)Ljava/util/stream/Stream;"
	))
	Stream<BlockPos> blocksInside(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
		return BlockPos4.betweenClosedStream(
			minX, minY, minZ, this.minBlockW(),
			maxX, maxY, maxZ, this.maxBlockW()
		);
	}

	@Redirect(method = "cube", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;betweenClosedStream(IIIIII)Ljava/util/stream/Stream;"
	))
	private static Stream<SectionPos> cube(
		int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
		@Local(argsOnly = true, name = "center") SectionPos center,
		@Local(argsOnly = true, name = "radius") int radius
	) {
		final int w = center.w();
		return SectionPos4.betweenClosedStream(minX, minY, minZ, w - radius, maxX, maxY, maxZ, w + radius);
	}

	@Redirect(method = "aroundChunk", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;betweenClosedStream(IIIIII)Ljava/util/stream/Stream;"
	))
	private static Stream<SectionPos> aroundChunk(
		int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
		@Local(argsOnly = true, name = "center") ChunkPos center,
		@Local(argsOnly = true, name = "radius") int radius
	) {
		final int w = center.w();
		return SectionPos4.betweenClosedStream(minX, minY, minZ, w - radius, maxX, maxY, maxZ, w + radius);
	}

	@Overwrite
	public static Stream<SectionPos> betweenClosedStream(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
		throw Err4.arguments3("SectionPos4#betweenClosedStream");
	}

	@Redirect(method = "aroundAndAtBlockPos(Lnet/minecraft/core/BlockPos;Lit/unimi/dsi/fastutil/longs/LongConsumer;)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;aroundAndAtBlockPos(IIILit/unimi/dsi/fastutil/longs/LongConsumer;)V"
	))
	private static void aroundAndAtBlockPos(
		int blockX, int blockY, int blockZ, LongConsumer sectionConsumer,
		@Local(argsOnly = true, name = "blockPos") BlockPos blockPos
	) {
		SectionPos4.aroundAndAtBlockPos(blockX, blockY, blockZ, blockPos.getW(), sectionConsumer);
	}

	@Redirect(method = "aroundAndAtBlockPos(JLit/unimi/dsi/fastutil/longs/LongConsumer;)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;aroundAndAtBlockPos(IIILit/unimi/dsi/fastutil/longs/LongConsumer;)V"
	))
	private static void aroundAndAtBlockPos(
		int blockX, int blockY, int blockZ, LongConsumer sectionConsumer,
		@Local(argsOnly = true, name = "blockPos") long blockPos
	) {
		SectionPos4.aroundAndAtBlockPos(blockX, blockY, blockZ, BlockPos4.getW(blockPos), sectionConsumer);
	}

	@Overwrite
	public static void aroundAndAtBlockPos(int blockX, int blockY, int blockZ, LongConsumer sectionConsumer) {
		throw Err4.arguments3("SectionPos4#aroundAndAtBlockPos");
	}
}
