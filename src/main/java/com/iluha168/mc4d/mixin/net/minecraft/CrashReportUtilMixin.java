package com.iluha168.mc4d.mixin.net.minecraft;

import com.iluha168.mc4d.api.net.minecraft.CrashReportUtil4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.CrashReportUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CrashReportUtil.class)
class CrashReportUtilMixin implements CrashReportUtil4 {
	@Overwrite
	@Deprecated
	public static String formatLocation(LevelHeightAccessor levelHeightAccessor, double x, double y, double z) {
		throw Err4.arguments3("CrashReportUtil4#formatLocation");
	}

	@Redirect(method = "formatLocation(Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/core/BlockPos;)Ljava/lang/String;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/CrashReportUtil;formatLocation(Lnet/minecraft/world/level/LevelHeightAccessor;III)Ljava/lang/String;"
	))
	private static String formatLocation(LevelHeightAccessor levelHeightAccessor, int x, int y, int z, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		return CrashReportUtil4.formatLocation(levelHeightAccessor, x, y, z, Vec4i.getW(pos));
	}

	@Overwrite
	@Deprecated
	public static String formatLocation(LevelHeightAccessor levelHeightAccessor, int x, int y, int z) {
		throw Err4.arguments3("CrashReportUtil4#formatLocation");
	}
}
