package com.iluha168.mc4d.mixin.net.minecraft.world.level.blockscan;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.blockscan.BlockScanUtils4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.blockscan.BlockScanUtils;
import net.minecraft.world.level.blockscan.BlockStateConsumer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

@Mixin(BlockScanUtils.class)
class BlockScanUtilsMixin implements BlockScanUtils4 {
	@Redirect(method = "findBlocks(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Ljava/util/function/Predicate;Ljava/util/function/BiPredicate;Lnet/minecraft/world/level/blockscan/BlockStateConsumer;)Z", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/blockscan/BlockScanUtils;sectionBasedScan(Lnet/minecraft/world/level/LevelReader;IIIIIILjava/util/function/Predicate;Ljava/util/function/BiPredicate;Lnet/minecraft/world/level/blockscan/BlockStateConsumer;)Z"
	))
	private static boolean findBlocks(
		LevelReader level, int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
		Predicate<BlockState> predicate, BiPredicate<BlockState, BlockPos> positionPredicate, BlockStateConsumer consumer,
		@Local(argsOnly = true, name = "from") BlockPos from,
		@Local(argsOnly = true, name = "to") BlockPos to
	) {
		final int fromW = Vec4i.getW(from);
		final int toW = Vec4i.getW(to);
		final int minW = Math.min(fromW, toW);
		final int maxW = Math.max(fromW, toW);
		return BlockScanUtils4.sectionBasedScan(
			level,
			minX, minY, minZ, minW,
			maxX, maxY, maxZ, maxW,
			predicate, positionPredicate, consumer
		);
	}

	@Overwrite
	@Deprecated
	private static boolean sectionBasedScan(
		LevelReader level, int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
		Predicate<BlockState> predicate, BlockStateConsumer consumer
	) {
		throw Err4.arguments3("BlockScanUtils4#sectionBasedScan");
	}

	@Overwrite
	@Deprecated
	private static boolean sectionBasedScan(
		LevelReader level, int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
		Predicate<BlockState> predicate, BiPredicate<BlockState, BlockPos> positionPredicate, BlockStateConsumer consumer
	) {
		throw Err4.arguments3("BlockScanUtils4#sectionBasedScan");
	}

	@Overwrite
	@Deprecated
	public static boolean findBlocksInSection(
		LevelChunkSection section, BlockPos origin, int fromX, int fromY, int fromZ, int toX, int toY, int toZ,
		Predicate<BlockState> predicate, BlockStateConsumer consumer
	) {
		throw Err4.arguments3("BlockScanUtils4#findBlocksInSection");
	}

	@Overwrite
	@Deprecated
	public static boolean findBlocksInSection(
		LevelChunkSection section, BlockPos origin, int fromX, int fromY, int fromZ, int toX, int toY, int toZ,
		Predicate<BlockState> predicate, BiPredicate<BlockState, BlockPos> positionPredicate, BlockStateConsumer consumer
	) {
		throw Err4.arguments3("BlockScanUtils4#findBlocksInSection");
	}
}
