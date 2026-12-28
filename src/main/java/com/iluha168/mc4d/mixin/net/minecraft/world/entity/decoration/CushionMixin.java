package com.iluha168.mc4d.mixin.net.minecraft.world.entity.decoration;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.decoration.Cushion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Cushion.class)
abstract class CushionMixin extends BlockAttachedEntityMixin {
	@SuppressWarnings({"deprecation", "RedundantMethodOverride"})
	@Overwrite
	@Deprecated
	public void setPos(double x, double y, double z) {
		throw Err4.arguments3("Entity4#setPos");
	}
	@Override
	public void setPos(double x, double y, double z, double w) {
		this.setPosRaw(x, y, z, w);
		super.setPos(x, y, z, w);
	}

	// TODO showBreakingParticles
	// TODO hasAnchorBelow
	// TODO isAnchorBuried
}
