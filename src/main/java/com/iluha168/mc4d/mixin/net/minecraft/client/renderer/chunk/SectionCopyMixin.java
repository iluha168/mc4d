package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.chunk;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.PalettedContainer4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.CrashReportDetail;
import net.minecraft.CrashReportUtil;
import net.minecraft.client.renderer.chunk.SectionCopy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SectionCopy.class)
class SectionCopyMixin {
	@Shadow
	@Final
	private LevelHeightAccessor levelHeightAccessor;

	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = @(?)")
	@Inject(method = "getBlockState", at = @At("MIXINEXTRAS:EXPRESSION"))
	void getBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> cir, @Share("w") LocalIntRef w) {
		w.set(Vec4i.getW(pos));
	}
	@SuppressWarnings("unchecked")
	@Redirect(method = "getBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/PalettedContainer;get(III)Ljava/lang/Object;"
	))
	private <T> T getBlockState(PalettedContainer<T> section, int x, int y, int z, @Share("w") LocalIntRef w) {
		return ((PalettedContainer4<T>) section).get(x, y, z, SectionPos.sectionRelative(w.get()));
	}
	@ModifyArg(method = "getBlockState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/CrashReportCategory;setDetail(Ljava/lang/String;Lnet/minecraft/CrashReportDetail;)Lnet/minecraft/CrashReportCategory;"
	))
	CrashReportDetail<String> getBlockState_formatLocation(CrashReportDetail<String> callback, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		return () -> CrashReportUtil.formatLocation(this.levelHeightAccessor, pos);
	}
}
