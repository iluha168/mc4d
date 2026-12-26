package com.iluha168.mc4d.mixin.net.minecraft.server.level;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.util.StaticCache3D;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelAccessor4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelReader4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.ChunkAccess4;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.Heightmap4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.DevUtil;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;
import java.util.function.Supplier;

@Mixin(WorldGenRegion.class)
abstract class WorldGenRegionMixin implements LevelAccessor4 {
	@Shadow
	@Final
	private ChunkAccess center;

	@Shadow
	@Final
	private ChunkStep generatingStep;

	@SuppressWarnings("NullableProblems")
	@Shadow
	@Final
	private StaticCache2D<@Nullable ChunkAccess> cache;

	@Shadow
	@Final
	private ServerLevel level;

	@Shadow
	private @Nullable Supplier<String> currentlyGenerating;

	@Shadow	@Final
	private int centerChunkX;

	@Shadow
	@Final
	private int centerChunkZ;

	@Unique
	private int centerChunkW;

	@Shadow
	@Final
	private int writeRadius;

	@SuppressWarnings("NullableProblems")
	@Redirect(method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/util/StaticCache2D;map(Lnet/minecraft/util/StaticCache2D$MappingFunction;)Lnet/minecraft/util/StaticCache2D;"
	))
	StaticCache2D<@Nullable ChunkAccess> init_cache(
		StaticCache2D<GenerationChunkHolder> cache, StaticCache2D.MappingFunction<GenerationChunkHolder, ChunkAccess> function,
		@Local(argsOnly = true, name = "generatingStep") ChunkStep generatingStep,
		@Local(argsOnly = true, name = "center") ChunkAccess center
	) {
		final ChunkPos4 centerPos = ChunkPos4.as(center.getPos());
		return ((StaticCache3D<GenerationChunkHolder>) cache).map((holder, x, z, w) -> {
			final int distance = centerPos.getChessboardDistance(x, z, w);
			ChunkStatus maxAllowedStatus = distance >= generatingStep.directDependencies().size() ? null : generatingStep.directDependencies().get(distance);
			return maxAllowedStatus == null ? null : holder.getChunkIfPresentUnchecked(maxAllowedStatus);
		});
	}
	@Inject(method = "<init>", at = @At("TAIL"))
	void init_centerChunkW(ServerLevel level, StaticCache2D<GenerationChunkHolder> cache, ChunkStep generatingStep, ChunkAccess center, CallbackInfo ci) {
		this.centerChunkW = ChunkPos4.as(center.getPos()).w();
	}

	@Overwrite
	public @Nullable ChunkAccess getChunk(int chunkX, int chunkZ, ChunkStatus targetStatus, boolean loadOrGenerate) {
		throw Err4.arguments3("LevelReader4#getChunk");
	}
	@Override
	public @Nullable ChunkAccess getChunk(int chunkX, int chunkZ, int chunkW, ChunkStatus targetStatus, boolean loadOrGenerate) {
		int distance = ChunkPos4.as(this.center.getPos()).getChessboardDistance(chunkX, chunkZ, chunkW);
		ChunkStatus maxAllowedStatus = distance >= this.generatingStep.directDependencies().size()
			? null
			: this.generatingStep.directDependencies().get(distance);
		ChunkAccess chunk;
		if (maxAllowedStatus != null) {
			chunk = ((StaticCache3D<@Nullable ChunkAccess>) this.cache).get(chunkX, chunkZ, chunkW);
			if (chunk != null && targetStatus.isOrBefore(maxAllowedStatus)) {
				return chunk;
			}
		} else {
			chunk = null;
		}

		CrashReport report = CrashReport.forThrowable(
			new IllegalStateException("Requested chunk unavailable during world generation"), "Exception generating new chunk"
		);
		CrashReportCategory category = report.addCategory("Chunk request details");
		category.setDetail("Requested chunk", String.format(Locale.ROOT, "%d, %d, %d", chunkX, chunkZ, chunkW));
		category.setDetail("Generating status", () -> this.generatingStep.targetStatus().getName());
		category.setDetail("Requested status", targetStatus::getName);
		category.setDetail("Actual status", () -> chunk == null ? "[out of cache bounds]" : chunk.getPersistedStatus().getName());
		category.setDetail("Maximum allowed status", () -> maxAllowedStatus == null ? "null" : maxAllowedStatus.getName());
		category.setDetail("Dependencies", this.generatingStep.directDependencies()::toString);
		category.setDetail("Requested distance", distance);
		category.setDetail("Generating chunk", this.center.getPos()::toString);
		throw new ReportedException(report);
	}

	@Override
	public ChunkAccess getChunk(int chunkX, int chunkZ, int chunkW) {
		return this.getChunk(chunkX, chunkZ, chunkW, ChunkStatus.EMPTY);
	}

	@Overwrite
	@Deprecated
	public boolean hasChunk(int chunkX, int chunkZ) {
		throw Err4.arguments2("LevelReader4#hasChunk");
	}
	@Override
	public boolean hasChunk(int chunkX, int chunkZ, int chunkW) {
		int distance = ChunkPos4.as(this.center.getPos()).getChessboardDistance(chunkX, chunkZ, chunkW);
		return distance < this.generatingStep.directDependencies().size();
	}

	@Redirect(method = "getBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/WorldGenRegion;warnIfReadOutsideWriteZone(II)V"
	))
	void getBlockState_warnIfReadOutsideWriteZone(
		WorldGenRegion instance, int chunkX, int chunkZ,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Share("chunkW") LocalIntRef chunkW
	) {
		chunkW.set(SectionPos.blockToSectionCoord(Vec4i.getW(pos)));
		this.warnIfReadOutsideWriteZone(chunkX, chunkZ, chunkW.get());
	}
	@Redirect(method = "getBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/WorldGenRegion;getChunk(II)Lnet/minecraft/world/level/chunk/ChunkAccess;"
	))
	ChunkAccess getBlockState_getChunk(WorldGenRegion instance, int chunkX, int chunkZ, @Share("chunkW") LocalIntRef chunkW) {
		return this.getChunk(chunkX, chunkZ, chunkW.get());
	}

	@Redirect(method = "getFluidState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/WorldGenRegion;warnIfReadOutsideWriteZone(II)V"
	))
	void getFluidState_warnIfReadOutsideWriteZone(
		WorldGenRegion instance, int chunkX, int chunkZ,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Share("chunkW") LocalIntRef chunkW
	) {
		chunkW.set(SectionPos.blockToSectionCoord(Vec4i.getW(pos)));
		this.warnIfReadOutsideWriteZone(chunkX, chunkZ, chunkW.get());
	}
	@Redirect(method = "getFluidState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/WorldGenRegion;getChunk(II)Lnet/minecraft/world/level/chunk/ChunkAccess;"
	))
	ChunkAccess getFluidState_getChunk(WorldGenRegion instance, int chunkX, int chunkZ, @Share("chunkW") LocalIntRef chunkW) {
		return this.getChunk(chunkX, chunkZ, chunkW.get());
	}

	// TODO getNearestPlayer

	@Override
	public Holder<Biome> getUncachedBiome(int x, int y, int z, int w) {
		return ((LevelReader4) this.level).getUncachedBiome(x, y, z, w);
	}

	@Overwrite
	@Deprecated
	private void warnIfReadOutsideWriteZone(int chunkX, int chunkZ) {
		throw Err4.arguments2(null);
	}
	@Unique
	private void warnIfReadOutsideWriteZone(int chunkX, int chunkZ, int chunkW) {
		if (this.centerChunkX != chunkX || this.centerChunkZ != chunkZ || this.centerChunkW != chunkW) {
			if (!this.isWithinWriteZone(chunkX, chunkZ, chunkW)) {
				final int readDistance = ChunkPos4.as(this.center.getPos()).getChessboardDistance(chunkX, chunkZ, chunkW);
				String warning = "Detected unsafe terrain read during worldgen: reading from chunk ["
					+ chunkX + ", " + chunkZ + ", " + chunkW
					+ "] while generating chunk [" + this.centerChunkX + ", " + this.centerChunkZ + ", " + this.centerChunkW
					+ "] (distance: " + readDistance
					+ ", write radius: " + this.writeRadius
					+ "), step: " + this.generatingStep.targetStatus().getName()
					+ (this.currentlyGenerating == null ? "" : ", currently generating: " + this.currentlyGenerating.get());
				DevUtil.logAndPauseIfInIde(warning);
			}
		}
	}

	@Redirect(method = "findBlocksIn", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/WorldGenRegion;warnIfReadOutsideWriteZone(II)V"
	))
	void findBlocksIn(
		WorldGenRegion instance, int chunkX, int chunkZ,
		@Local(argsOnly = true, name = "from") BlockPos from,
		@Local(argsOnly = true, name = "to") BlockPos to
	) {
		final int fromChunkW = SectionPos.blockToSectionCoord(Vec4i.getW(from));
		final int toChunkW = SectionPos.blockToSectionCoord(Vec4i.getW(to));
		for (int chunkW = fromChunkW; chunkW <= toChunkW; chunkW++) {
			this.warnIfReadOutsideWriteZone(chunkX, chunkZ, chunkW);
		}
	}

	@Redirect(method = "isWithinWriteZone(Lnet/minecraft/core/BlockPos;)Z", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/WorldGenRegion;isWithinWriteZone(II)Z"
	))
	boolean isWithinWriteZone_BlockPos(WorldGenRegion instance, int chunkX, int chunkZ, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		return this.isWithinWriteZone(chunkX, chunkZ, SectionPos.blockToSectionCoord(Vec4i.getW(pos)));
	}

	@Overwrite
	@Deprecated
	private boolean isWithinWriteZone(int chunkX, int chunkZ) {
		throw Err4.arguments2(null);
	}
	@Unique
	private boolean isWithinWriteZone(int chunkX, int chunkZ, int chunkW) {
		return Math.abs(this.centerChunkX - chunkX) <= this.writeRadius
			&& Math.abs(this.centerChunkZ - chunkZ) <= this.writeRadius
			&& Math.abs(this.centerChunkW - chunkW) <= this.writeRadius;
	}

	@Definition(id = "chunkZ", local = @Local(type = int.class, name = "chunkZ"))
	@Expression("? + chunkZ")
	@ModifyExpressionValue(method = "ensureCanWrite", at = @At("MIXINEXTRAS:EXPRESSION"))
	String ensureCanWrite(String message, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		return message + ", " + SectionPos.blockToSectionCoord(Vec4i.getW(pos));
	}

	@Inject(method = "setBlock", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/nbt/CompoundTag;putString(Ljava/lang/String;Ljava/lang/String;)V"
	))
	void setBlock(BlockPos pos, BlockState blockState, int updateFlags, int updateLimit, CallbackInfoReturnable<Boolean> cir, @Local(name = "tag") CompoundTag tag) {
		tag.putInt("w", Vec4i.getW(pos));
	}

	@Redirect(method = "addFreshEntity", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/WorldGenRegion;getChunk(II)Lnet/minecraft/world/level/chunk/ChunkAccess;"
	))
	ChunkAccess addFreshEntity(WorldGenRegion instance, int chunkX, int chunkZ, @Local(argsOnly = true, name = "entity") Entity entity) {
		final int wc =SectionPos.blockToSectionCoord(((Entity4) entity).getBlockW());
		return ((LevelReader4) instance).getChunk(chunkX, chunkZ, wc);
	}

	// TODO getCurrentDifficultyAt

	@Overwrite
	@Deprecated
	public int getHeight(Heightmap.Types type, int x, int z) {
		throw Err4.arguments2("LevelReader4#getHeight");
	}
	@Override
	public int getHeight(Heightmap.Types type, int x, int z, int w) {
		final int chunkX = SectionPos.blockToSectionCoord(x);
		final int chunkZ = SectionPos.blockToSectionCoord(z);
		final int chunkW = SectionPos.blockToSectionCoord(w);
		this.warnIfReadOutsideWriteZone(chunkX, chunkZ, chunkW);
		return ((ChunkAccess4) this.getChunk(chunkX, chunkZ, chunkW)).getHeight(
			type,
			SectionPos.sectionRelative(x),
			SectionPos.sectionRelative(z),
			SectionPos.sectionRelative(w)
		) + 1;
	}

	@Overwrite
	@Deprecated
	public boolean anyHeightMatches(Heightmap.Types type, int minX, int minZ, int maxX, int maxZ, int requiredMinY, int requiredMaxY) {
		throw Err4.arguments2("LevelReader4#anyHeightMatches");
	}
	@Override
	public boolean anyHeightMatches(
		Heightmap.Types type,
		int minX, int minZ, int minW,
		int maxX, int maxZ, int maxW,
		int requiredMinY, int requiredMaxY
	) {
		for (int chunkW = SectionPos.blockToSectionCoord(minW); chunkW <= SectionPos.blockToSectionCoord(maxW); chunkW++) {
			final int wFrom = Math.max(minW, SectionPos.sectionToBlockCoord(chunkW));
			final int wTo = Math.min(maxW, SectionPos.sectionToBlockCoord(chunkW, 15));

			for (int chunkZ = SectionPos.blockToSectionCoord(minZ); chunkZ <= SectionPos.blockToSectionCoord(maxZ); chunkZ++) {
				final int zFrom = Math.max(minZ, SectionPos.sectionToBlockCoord(chunkZ));
				final int zTo = Math.min(maxZ, SectionPos.sectionToBlockCoord(chunkZ, 15));

				for (int chunkX = SectionPos.blockToSectionCoord(minX); chunkX <= SectionPos.blockToSectionCoord(maxX); chunkX++) {
					this.warnIfReadOutsideWriteZone(chunkX, chunkZ, chunkW);
					final Heightmap4 heightmap = (Heightmap4) this.getChunk(chunkX, chunkZ, chunkW).getHeightmap(type);
					final int xFrom = Math.max(minX, SectionPos.sectionToBlockCoord(chunkX));
					final int xTo = Math.min(maxX, SectionPos.sectionToBlockCoord(chunkX, 15));

					for (int x = xFrom; x <= xTo; x++)
						for (int z = zFrom; z <= zTo; z++)
							for (int w = wFrom; w <= wTo; w++) {
								final int height = heightmap.getFirstAvailable(
									SectionPos.sectionRelative(x),
									SectionPos.sectionRelative(z),
									SectionPos.sectionRelative(w)
								);
								if (height >= requiredMinY && height <= requiredMaxY) {
									return true;
								}
							}
				}
			}
		}
		return false;
	}

	@Overwrite
	@Deprecated
	public void addParticle(ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd) {
		throw Err4.arguments3("LevelAccessor4#addParticle");
	}
	@Override
	public void addParticle(ParticleOptions particle, double x, double y, double z, double w, double xd, double yd, double zd, double wd) {}
}
