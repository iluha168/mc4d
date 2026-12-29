package com.iluha168.mc4d.mixin.net.minecraft;

import com.iluha168.mc4d.api.net.minecraft.CrashReportUtil4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.CrashReportUtil;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(CrashReportUtil.class)
class CrashReportUtilMixin implements CrashReportUtil4 {
	@Overwrite
	@Deprecated
	public static String formatLocation(LevelHeightAccessor levelHeightAccessor, double x, double y, double z) {
		throw Err4.arguments3("CrashReportUtil4#formatLocation");
	}

	@Overwrite
	@Deprecated
	public static String formatLocation(LevelHeightAccessor levelHeightAccessor, int x, int y, int z) {
		throw Err4.arguments3("CrashReportUtil4#formatLocation");
	}
}
