package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.DebugLevelSource4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk.ChunkGeneratorMixin;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugLevelSource.class)
class DebugLevelSourceMixin extends ChunkGeneratorMixin implements DebugLevelSource4 {
	@ModifyExpressionValue(method = "applyBiomeDecoration", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/ChunkAccess;getPos()Lnet/minecraft/world/level/ChunkPos;"
	))
	ChunkPos applyBiomeDecoration_chunkW(ChunkPos centerPos, @Share("chunkW") LocalIntRef chunkW) {
		chunkW.set(ChunkPos4.as(centerPos).w());
		return centerPos;
	}
	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = @(0)")
	@Inject(method = "applyBiomeDecoration", at = @At("MIXINEXTRAS:EXPRESSION"))
	void applyBiomeDecoration_w(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager, CallbackInfo ci, @Share("w") LocalIntRef w) {
		w.set(0);
	}
	// This does apply properly, IDE is lying. Hold on, what?
	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = z + @(1)")
	@ModifyExpressionValue(method = "applyBiomeDecoration", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static int applyBiomeDecoration_incrementW(
		int one,
		@Share("w") LocalIntRef w
	) {
		w.set(w.get() + 1);
		if (w.get() < SectionPos.SECTION_SIZE) return 0;
		w.set(0);
		return 1;
	}
	@Definition(id = "worldZ", local = @Local(type = int.class, name = "worldZ"))
	@Expression("worldZ = @(?)")
	@Inject(method = "applyBiomeDecoration", at = @At("MIXINEXTRAS:EXPRESSION"))
	void applyBiomeDecoration_worldW(
		WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager, CallbackInfo ci,
		@Share("chunkW") LocalIntRef chunkW,
		@Share("w") LocalIntRef w,
		@Share("worldW") LocalIntRef worldW
	) {
		worldW.set(SectionPos.sectionToBlockCoord(chunkW.get(), w.get()));
	}
	@Redirect(method = "applyBiomeDecoration", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;set(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	BlockPos.MutableBlockPos applyBiomeDecoration_set(BlockPos.MutableBlockPos instance, int x, int y, int z, @Share("worldW") LocalIntRef worldW) {
		return ((BlockPos4.MutableBlockPos) instance).set(x, y, z, worldW.get());
	}
	@WrapOperation(method = "applyBiomeDecoration", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/DebugLevelSource;getBlockStateFor(II)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState applyBiomeDecoration_getBlockStateFor(DebugLevelSource instance, int worldX, int worldZ, Operation<BlockState> original, @Share("worldW") LocalIntRef worldW) {
		return worldW.get() == SLICE_W ? original.call(instance, worldX, worldZ) : Blocks.AIR.defaultBlockState();
	}

	@Overwrite
	@Deprecated
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
		throw Err4.arguments2("ChunkGenerator4#getBaseColumn");
	}
	@Override
	public NoiseColumn getBaseColumn(int x, int z, int w, LevelHeightAccessor heightAccessor, RandomState randomState) {
		return new NoiseColumn(heightAccessor.getMinY(), 0);
	}

	@Inject(method = "spawnOriginalMobs", at = @At("HEAD"), cancellable = true)
	void spawnOriginalMobs(WorldGenRegion worldGenRegion, CallbackInfo ci) {
		if (ChunkPos4.as(worldGenRegion.getCenter()).w() != SectionPos.blockToSectionCoord(SLICE_W)) ci.cancel();
	}

	@Redirect(method = "spawnEntity", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setPos(DDD)V"
	))
	void spawnEntity_setPos(Entity entity, double x, double y, double z) {
		entity.setPos(new Vec4(x, y, z, SLICE_W));
	}
	@Redirect(method = "spawnEntity", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/AgeableMob;setPos(DDD)V"
	))
	void spawnEntity_baby(AgeableMob baby, double x, double y, double z) {
		baby.setPos(new Vec4(x, y, z, SLICE_W));
	}

	@Inject(method = "addEntity", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setYRot(F)V"
	))
	void addEntity(WorldGenRegion worldGenRegion, Entity entity, CallbackInfo ci) {
		final Entity4 entity4 = (Entity4) entity;
		entity4.setWRot(0.0F);
		entity4.setVRot(0.0F);
	}
}
