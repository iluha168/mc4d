package com.iluha168.mc4d.api.net.minecraft.world.level.storage;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link LevelData}.
 */
public interface LevelData4 {
	/**
	 * Implemented by {@link LevelData.RespawnData}.
	 */
	interface RespawnData {
		default float wRot() { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default void setWRot(float wRot) { throw Err4.unimplemented(); }

		default float vRot() { throw Err4.unimplemented(); }
		@ApiStatus.Internal
		default void setVRot(float vRot) { throw Err4.unimplemented(); }


		static LevelData.RespawnData from(GlobalPos globalPos, float yaw, float pitch, float wRot, float vRot) {
			final LevelData.RespawnData respawnData = new LevelData.RespawnData(globalPos, yaw, pitch);
			respawnData.setWRot(wRot);
			respawnData.setVRot(vRot);
			return respawnData;
		}

		static LevelData.RespawnData of(ResourceKey<Level> dimension, BlockPos pos, float yaw, float pitch, float wRot, float vRot) {
			return RespawnData.from(
				GlobalPos.of(dimension, pos.immutable()),
				Mth.wrapDegrees(yaw),
				Math.clamp(pitch, -90.0F, 90.0F),
				Math.clamp(wRot, -90.0F, 90.0F),
				Mth.wrapDegrees(vRot)
			);
		}
	}
}
