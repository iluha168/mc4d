package com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk.status;

import com.iluha168.mc4d.api.net.minecraft.util.StaticCache3D;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelReader4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(ChunkStatusTasks.class)
class ChunkStatusTasksMixin {
	// TODO everything else

	@Definition(id = "x", local = @Local(type = int.class, name = "x"))
	@Definition(id = "chunkRadius", local = @Local(type = int.class, name = "chunkRadius", argsOnly = true))
	@Expression("x = ? - chunkRadius")
	@Inject(method = "collectPossibleBiomes", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static void collectPossibleBiomes_w(
		WorldGenRegion region, int chunkRadius, CallbackInfoReturnable<Set<Holder<Biome>>> cir,
		@Local(name = "center") ChunkPos center,
		@Share("w") LocalIntRef w
	) {
		w.set(ChunkPos4.as(center).w() - chunkRadius);
	}
	@Definition(id = "x", local = @Local(type = int.class, name = "x"))
	@Expression("x = x + @(1)")
	@ModifyExpressionValue(method = "collectPossibleBiomes", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static int collectPossibleBiomes_incrementW(
		int one,
		@Local(argsOnly = true, name = "chunkRadius") int chunkRadius,
		@Local(name = "center") ChunkPos center,
		@Share("w") LocalIntRef w
	) {
		final int centerW = ChunkPos4.as(center).w();
		w.set(w.get() + 1);
		if (w.get() <= centerW + chunkRadius) return 0;
		w.set(centerW - chunkRadius);
		return one;
	}
	@Redirect(method = "collectPossibleBiomes", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/WorldGenRegion;getChunk(II)Lnet/minecraft/world/level/chunk/ChunkAccess;"
	))
	private static ChunkAccess collectPossibleBiomes_getChunk(WorldGenRegion region, int x, int z, @Share("w") LocalIntRef w) {
		return ((LevelReader4) region).getChunk(x, z, w.get());
	}

	// TODO everything else

	@Redirect(method = "full", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/util/StaticCache2D;get(II)Ljava/lang/Object;"
	))
	private static <T> T full_get(StaticCache2D<T> chunks, int x, int z, @Local(name = "pos") ChunkPos pos) {
		return ((StaticCache3D<T>) chunks).get(x, z, ChunkPos4.as(pos).w());
	}

	// TODO everything else
}
