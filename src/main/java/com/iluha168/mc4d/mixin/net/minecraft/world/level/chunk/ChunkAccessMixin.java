package com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.api.net.minecraft.CrashReportUtil4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.level.blockscan.BlockScanUtils4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkAccess4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.LevelChunkSection4;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.Heightmap4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.blockscan.BlockStateConsumer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

@Mixin(ChunkAccess.class)
public abstract class ChunkAccessMixin implements ChunkAccess4 {
	@Shadow
	@Final
	public LevelChunkSection[] sections;

	@Shadow
	@Final
	protected ChunkPos chunkPos;

	@Shadow
	public abstract Heightmap getHeightmap(Heightmap.Types type);

	@ModifyArg(method = "getHeightmap", at = @At(
		value = "INVOKE",
		target = "Lorg/slf4j/Logger;error(Ljava/lang/String;[Ljava/lang/Object;)V"
	))
	String getHeightmap(String format) {
		return format + " " + ChunkPos4.as(this.chunkPos).w();
	}

	@Overwrite
	@Deprecated
	public int getHeight(Heightmap.Types type, int x, int z) {
		throw Err4.arguments2("ChunkAccess4#getHeight");
	}
	@Override
	public int getHeight(Heightmap.Types type, int x, int z, int w) {
		return ((Heightmap4) this.getHeightmap(type)).getFirstAvailable(
			SectionPos.sectionRelative(x),
			SectionPos.sectionRelative(z),
			SectionPos.sectionRelative(w)
		) - 1;
	}

	@Redirect(method = "findBlocks(Ljava/util/function/Predicate;Ljava/util/function/BiPredicate;Ljava/util/function/BiConsumer;)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/blockscan/BlockScanUtils;findBlocksInSection(Lnet/minecraft/world/level/chunk/LevelChunkSection;Lnet/minecraft/core/BlockPos;IIIIIILjava/util/function/Predicate;Ljava/util/function/BiPredicate;Lnet/minecraft/world/level/blockscan/BlockStateConsumer;)Z"
	))
	boolean findBlocks(
		LevelChunkSection section, BlockPos origin, int fromX, int fromY, int fromZ, int toX, int toY, int toZ,
		Predicate<BlockState> predicate, BiPredicate<BlockState, BlockPos> positionPredicate, BlockStateConsumer consumer
	) {
		return BlockScanUtils4.findBlocksInSection(
			section, origin, fromX, fromY, fromZ, fromZ, toX, toY, toZ, toZ, predicate, positionPredicate, consumer
		);
	}

	@Overwrite
	@Deprecated
	public Holder<Biome> getBiome(int x, int y, int z) {
		throw Err4.arguments3("BiomeResolver4#getBiome");
	}
	@Override
	public Holder<Biome> getBiome(int x, int y, int z, int w) {
		final LevelHeightAccessor This = (LevelHeightAccessor) this;
		try {
			final int clampedY = Math.clamp(y, This.getMinY(), This.getMaxY());
			return ((LevelChunkSection4) this.sections[This.getSectionIndex(clampedY)]).getBiome(
				SectionPos.sectionRelative(x),
				SectionPos.sectionRelative(clampedY),
				SectionPos.sectionRelative(z),
				SectionPos.sectionRelative(w)
			);
		} catch (Throwable t) {
			final CrashReport report = CrashReport.forThrowable(t, "Getting biome");
			final CrashReportCategory category = report.addCategory("Biome being got");
			category.setDetail("Location", () -> CrashReportUtil4.formatLocation(This, x, y, z, w));
			throw new ReportedException(report);
		}
	}

	@Redirect(method = "fillBiomes", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;fillBiome(Lnet/minecraft/world/level/biome/BiomeResolver;III)V"
	))
	void fillBiomes(LevelChunkSection section, BiomeResolver biomeResolver, int minX, int minY, int minZ, @Local(name = "pos") ChunkPos pos) {
		if (!(biomeResolver instanceof BiomeResolver4 biomeResolver4)) throw Err4.container3();
		final int minW = ChunkPos4.as(pos).getMinBlockW();
		((LevelChunkSection4) section).fillBiome(biomeResolver4, minX, minY, minZ, minW);
	}
}
