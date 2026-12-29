package com.iluha168.mc4d.api.net.minecraft.world.entity.item;

import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link net.minecraft.world.entity.item.FallingBlockEntity}.
 */
public interface FallingBlockEntity4 extends Entity4 {
	static FallingBlockEntity from(Level level, double x, double y, double z, double w, BlockState blockState) {
		FallingBlockEntity entity = new FallingBlockEntity(level, x, y, z, blockState);
		entity.init_finish(x, y, z, w);
		return entity;
	}
	@ApiStatus.Internal
	default void init_finish(double x, double y, double z, double w) { throw Err4.unimplemented(); }
}
