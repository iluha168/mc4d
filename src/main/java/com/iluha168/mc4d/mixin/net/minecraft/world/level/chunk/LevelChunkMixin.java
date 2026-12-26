package com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkSource4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.LevelChunk4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.LevelChunkSection4;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.Heightmap4;
import com.iluha168.mc4d.api.net.minecraft.world.level.lighting.ChunkSkyLightSources4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.CrashReportUtil;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(LevelChunk.class)
abstract class LevelChunkMixin extends ChunkAccessMixin implements LevelChunk4 {
	@Shadow
	@Final
	private static Logger LOGGER;

	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = @(?)")
	@Inject(method = "getBlockState", at = @At("MIXINEXTRAS:EXPRESSION"))
	void getBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> cir, @Share("w") LocalIntRef w) {
		w.set(Vec4i.getW(pos));
	}
	@Redirect(method = "getBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;getBlockState(III)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState getBlockState(LevelChunkSection currentSection, int sectionX, int sectionY, int sectionZ, @Share("w") LocalIntRef w) {
		return ((LevelChunkSection4) currentSection).getBlockState(sectionX, sectionY, sectionZ, SectionPos.sectionRelative(w.get()));
	}
	@ModifyArg(method = "getBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/CrashReportCategory;setDetail(Ljava/lang/String;Lnet/minecraft/CrashReportDetail;)Lnet/minecraft/CrashReportCategory;"
	))
	CrashReportDetail<String> getBlockState_formatLocation(CrashReportDetail<String> callback, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		return () -> CrashReportUtil.formatLocation((LevelChunk) (Object) this, pos);
	}

	@Overwrite
	public FluidState getFluidState(BlockPos pos) {
		final int x = pos.getX();
		final int y = pos.getY();
		final int z = pos.getZ();
		final int w = Vec4i.getW(pos);
		ChunkAccess This = ((ChunkAccess) (Object) this);
		try {
			int sectionIndex = This.getSectionIndex(y);
			if (sectionIndex >= 0 && sectionIndex < This.sections.length) {
				LevelChunkSection currentSection = This.sections[sectionIndex];
				if (!currentSection.hasOnlyAir()) {
					return ((LevelChunkSection4) currentSection).getFluidState(
						SectionPos.sectionRelative(x),
						SectionPos.sectionRelative(y),
						SectionPos.sectionRelative(z),
						SectionPos.sectionRelative(w)
					);
				}
			}

			return Fluids.EMPTY.defaultFluidState();
		} catch (Throwable var7) {
			CrashReport report = CrashReport.forThrowable(var7, "Getting fluid state");
			CrashReportCategory category = report.addCategory("Block being got");
			category.setDetail("Location", () -> CrashReportUtil.formatLocation(This, pos));
			throw new ReportedException(report);
		}
	}

	@Overwrite
	@Deprecated
	public FluidState getFluidState(int x, int y, int z) {
		throw Err4.arguments3("BlockGetter#getFluidState(BlockPos)");
	}

	@Redirect(method = "setBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState setBlockState_section(
		LevelChunkSection section, int sectionX, int sectionY, int sectionZ, BlockState state,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Share("localW") LocalIntRef localW
	) {
		localW.set(SectionPos.sectionRelative(Vec4i.getW(pos)));
		return ((LevelChunkSection4) section).setBlockState(sectionX, sectionY, sectionZ, localW.get(), state);
	}
	@Redirect(method = "setBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/Heightmap;update(IIILnet/minecraft/world/level/block/state/BlockState;)Z"
	))
	boolean setBlockState_updateHeightmaps(Heightmap heightmap, int localX, int localY, int localZ, BlockState state, @Share("localW") LocalIntRef localW) {
		return ((Heightmap4) heightmap).update(localX, localY, localZ, localW.get(), state);
	}
	@Redirect(method = "setBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/ChunkSource;onSectionEmptinessChanged(IIIZ)V"
	))
	void setBlockState_onSectionEmptinessChanged(ChunkSource instance, int sectionX, int sectionY, int sectionZ, boolean empty) {
		((ChunkSource4) instance).onSectionEmptinessChanged(sectionX, sectionY, sectionZ, ChunkPos4.as(this.chunkPos).w(), empty);
	}
	@Redirect(method = "setBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/lighting/ChunkSkyLightSources;update(Lnet/minecraft/world/level/BlockGetter;III)Z"
	))
	boolean setBlockState_updateSkyLightSources(ChunkSkyLightSources skyLightSources, BlockGetter level, int x, int y, int z, @Share("localW") LocalIntRef localW) {
		return ((ChunkSkyLightSources4) skyLightSources).update(level, x, y, z, localW.get());
	}
	@Redirect(method = "setBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;getBlockState(III)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState setBlockState(LevelChunkSection section, int sectionX, int sectionY, int sectionZ, @Share("localW") LocalIntRef localW) {
		return ((LevelChunkSection4) section).getBlockState(sectionX, sectionY, sectionZ, localW.get());
	}

	@Overwrite
	@Deprecated
	public void replaceWithPacketData(int chunkX, int chunkZ, ClientboundLevelChunkPacketData chunkData) {
		throw Err4.arguments2("LevelChunk4#replaceWithPacketData");
	}
	@Override
	public void replaceWithPacketData(int chunkX, int chunkZ, int chunkW, ClientboundLevelChunkPacketData chunkData) {
		final LevelChunk This = (LevelChunk) (Object) this;
		final FriendlyByteBuf buffer = chunkData.getReadBuffer();
		final Map<Heightmap.Types, long[]> heightmaps = chunkData.getHeightmaps();
		This.clearAllBlockEntities();

		for (final LevelChunkSection section : This.getSections()) {
			section.read(buffer);
		}

		heightmaps.forEach(This::setHeightmap);
		This.initializeLightSources();

		try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(This.problemPath(), LOGGER)) {
			((ClientboundLevelChunkPacketData4) chunkData).forEachBlockEntityTag(chunkX, chunkZ, chunkW, (pos, type, tag) -> {
				final BlockEntity blockEntity = This.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
				if (blockEntity != null && tag != null && blockEntity.getType() == type) {
					// Neo: let the BE handle update tag separate from disk serialization
					blockEntity.handleUpdateTag(TagValueInput.create(reporter.forChild(blockEntity.problemPath()), This.getLevel().registryAccess(), tag));
				}
			});
		}
	}
}
