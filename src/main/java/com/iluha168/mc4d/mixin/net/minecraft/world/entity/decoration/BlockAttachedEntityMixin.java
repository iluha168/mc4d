package com.iluha168.mc4d.mixin.net.minecraft.world.entity.decoration;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.mixin.net.minecraft.world.entity.EntityMixin;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlockAttachedEntity.class)
abstract class BlockAttachedEntityMixin extends EntityMixin {
	@Shadow
	protected BlockPos pos;

	@Shadow
	protected abstract void recalculateBoundingBox();

	// TODO push

	@SuppressWarnings({"deprecation", "RedundantMethodOverride"})
	@Overwrite
	@Deprecated
	public void setPos(double x, double y, double z) {
		throw Err4.arguments3("Entity4#setPos");
	}
	@Override
	public void setPos(double x, double y, double z, double w) {
		this.pos = BlockPos4.containing(x, y, z, w);
		this.recalculateBoundingBox();
		this.needsSync = true;
	}
}
