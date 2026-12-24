package com.iluha168.mc4d.mixin.net.minecraft.server.commands;

import com.iluha168.mc4d.api.net.minecraft.server.commands.ForceLoadCommand4;
import com.iluha168.mc4d.api.net.minecraft.server.level.ColumnPos4;
import com.iluha168.mc4d.api.net.minecraft.server.level.ServerLevel4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.SectionPos;
import net.minecraft.server.commands.ForceLoadCommand;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ForceLoadCommand.class)
class ForceLoadCommandMixin {
	@Redirect(method = "lambda$removeAll$0", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerLevel;setChunkForced(IIZ)Z"
	))
	private static boolean removeAll(ServerLevel level, int chunkX, int chunkZ, boolean forced, @Local(argsOnly = true, name = "chunk") long chunk) {
		return ((ServerLevel4) level).setChunkForced(chunkX, chunkZ, ChunkPos4.getW(chunk), forced);
	}

	@ModifyConstant(method = "changeForceLoad", constant = @Constant(intValue = -30000000))
	private static int changeForceLoad_minCoordinate(int value) {
		return -Level4.MAX_LEVEL_SIZE;
	}
	@ModifyConstant(method = "changeForceLoad", constant = @Constant(intValue = 30000000))
	private static int changeForceLoad_maxCoordinate(int value) {
		return Level4.MAX_LEVEL_SIZE;
	}
	@Definition(id = "maxZ", local = @Local(name = "maxZ", type = int.class))
	@Expression("maxZ < ?")
	@ModifyExpressionValue(method = "changeForceLoad", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static boolean changeForceLoad_wInLevel(
		boolean original,
		@Local(argsOnly = true, name = "from") ColumnPos from,
		@Local(argsOnly = true, name = "to") ColumnPos to,
		@Share("minChunkW") LocalIntRef minChunkW,
		@Share("maxChunkW") LocalIntRef maxChunkW
	) {
		final int fromW = ColumnPos4.as(from).w();
		final int toW = ColumnPos4.as(to).w();
		final int minW = Math.min(fromW, toW);
		final int maxW = Math.max(fromW, toW);
		if(original && minW >= -Level4.MAX_LEVEL_SIZE && maxW < Level4.MAX_LEVEL_SIZE) {
			minChunkW.set(SectionPos.blockToSectionCoord(minW));
			maxChunkW.set(SectionPos.blockToSectionCoord(maxW));
			return true;
		}
		return false;
	}
	@Definition(id = "chunkCount", local = @Local(name = "chunkCount", type = long.class))
	@Expression("chunkCount = @(?)")
	@ModifyExpressionValue(method = "changeForceLoad", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static long changeForceLoad_chunkCount(
		long original,
		@Share("minChunkW") LocalIntRef minChunkW,
		@Share("maxChunkW") LocalIntRef maxChunkW
	) {
		return original * (maxChunkW.get() - minChunkW.get() + 1L);
	}
	@Definition(id = "z", local = @Local(name = "z", type = int.class))
	@Definition(id = "minChunkZ", local = @Local(name = "minChunkZ", type = int.class))
	@Expression("z = @(minChunkZ)")
	@Inject(method = "changeForceLoad", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static void changeForceLoad_resetW(
		CommandSourceStack source, ColumnPos from, ColumnPos to, boolean add, CallbackInfoReturnable<Integer> cir,
		@Share("w") LocalIntRef w,
		@Share("minChunkW") LocalIntRef minChunkW
	) {
		w.set(minChunkW.get());
	}
	@ModifyExpressionValue(method = "changeForceLoad", at = @At(
		value = "NEW",
		target = "(II)Lnet/minecraft/world/level/ChunkPos;"
	))
	private static ChunkPos changeForceLoad_trackedPos(ChunkPos original, @Share("w") LocalIntRef w) {
		ChunkPos4.as(original).setW(w.get());
		return original;
	}
	@Redirect(method = "changeForceLoad", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerLevel;setChunkForced(IIZ)Z"
	))
	private static boolean changeForceLoad_setChunkForced(ServerLevel level, int chunkX, int chunkZ, boolean forced, @Share("w") LocalIntRef w) {
		return ((ServerLevel4) level).setChunkForced(chunkX, chunkZ, w.get(), forced);
	}
	@Definition(id = "z", local = @Local(name = "z", type = int.class))
	@Expression("z = z + @(1)")
	@ModifyExpressionValue(method = "changeForceLoad", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static int changeForceLoad_incrementW(
		int one,
		@Share("w") LocalIntRef w,
		@Share("minChunkW") LocalIntRef minChunkW,
		@Share("maxChunkW") LocalIntRef maxChunkW
	) {
		if (w.get() < maxChunkW.get()) {
			w.set(w.get() + 1);
			return 0;
		}
		w.set(minChunkW.get());
		return one;
	}
	@ModifyArg(method = "changeForceLoad", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/commands/CommandResponseTracker;sendFeedback(Lnet/minecraft/commands/CommandSourceStack;ZLnet/minecraft/server/commands/CommandResponseTracker$MessagesWithArg;Ljava/lang/Object;)I"
	))
	private static Object changeForceLoad_ForceLoadParams(
		Object params,
		@Share("minChunkW") LocalIntRef minChunkW,
		@Share("maxChunkW") LocalIntRef maxChunkW
	) {
		final ForceLoadCommand4.ForceLoadParams params4 = (ForceLoadCommand4.ForceLoadParams) params;
		params4.setMinChunkW(minChunkW.get());
		params4.setMaxChunkW(maxChunkW.get());
		return params;
	}

	@Mixin(targets = "net.minecraft.server.commands.ForceLoadCommand$ForceLoadParams")
	static class ForceLoadParamsMixin implements ForceLoadCommand4.ForceLoadParams {
		@Unique
		private int minChunkW;
		@Unique
		private int maxChunkW;

		@Override
		public void setMinChunkW(int minChunkW) {
			this.minChunkW = minChunkW;
		}

		@Override
		public void setMaxChunkW(int maxChunkW) {
			this.maxChunkW = maxChunkW;
		}

		@ModifyExpressionValue(method = "min", at = @At(
			value = "NEW",
			target = "(II)Lnet/minecraft/world/level/ChunkPos;"
		))
		ChunkPos min(ChunkPos original) {
			ChunkPos4.as(original).setW(this.minChunkW);
			return original;
		}

		@ModifyExpressionValue(method = "max", at = @At(
			value = "NEW",
			target = "(II)Lnet/minecraft/world/level/ChunkPos;"
		))
		ChunkPos max(ChunkPos original) {
			ChunkPos4.as(original).setW(this.maxChunkW);
			return original;
		}
	}
}
