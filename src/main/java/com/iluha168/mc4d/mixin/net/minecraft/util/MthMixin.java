package com.iluha168.mc4d.mixin.net.minecraft.util;

import com.iluha168.mc4d.api.net.minecraft.util.Mth4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Mth.class)
class MthMixin implements Mth4 {
	// TODO everything

	@Overwrite
	@Deprecated
	public static long getSeed(int x, int y, int z) {
		throw Err4.arguments3("Mth4#getSeed");
	}

	// TODO everything
}
