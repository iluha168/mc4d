package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Display.class)
abstract class DisplayMixin extends EntityMixin {
	@Shadow
	private void updateCulling() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	// TODO getInterpolatedBoundingBox

	@SuppressWarnings({"RedundantMethodOverride", "deprecation"})
	@Overwrite
	@Deprecated
	public void setPos(double x, double y, double z) {
		throw Err4.arguments3("Entity4#setPos");
	}
	@Override
	public void setPos(double x, double y, double z, double w) {
		super.setPos(x, y, z, w);
		this.updateCulling();
	}

	// TODO updateCulling
}
