package com.iluha168.mc4d.api.net.minecraft.world.level.portal;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;

import java.util.Set;

/**
 * Implemented by {@link TeleportTransition}.
 */
public interface TeleportTransition4 {
	default float wRot() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setWRot(float wRot) { throw Err4.unimplemented(); }

	default float vRot() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setVRot(float vRot) { throw Err4.unimplemented(); }

	default TeleportTransition withRotation(float yRot, float xRot, float wRot, float vRot) { throw Err4.unimplemented(); }

	static TeleportTransition from(
		ServerLevel newLevel,
		Vec3 position,
		Vec3 deltaMovement,
		float yRot,
		float xRot,
		float wRot,
		float vRot,
		boolean missingRespawnBlock,
		boolean asPassenger,
		Set<Relative> relatives,
		TeleportTransition.PostTeleportTransition postTeleportTransition
	) {
		final TeleportTransition transition = new TeleportTransition(newLevel, position, deltaMovement, yRot, xRot, missingRespawnBlock, asPassenger, relatives, postTeleportTransition);
		transition.setWRot(wRot);
		transition.setVRot(vRot);
		return transition;
	}
	static TeleportTransition from(
		ServerLevel newLevel,
		Vec3 pos,
		Vec3 speed,
		float yRot,
		float xRot,
		float wRot,
		float vRot,
		TeleportTransition.PostTeleportTransition postTeleportTransition
	) {
		return TeleportTransition4.from(newLevel, pos, speed, yRot, xRot, wRot, vRot, Set.of(), postTeleportTransition);
	}
	static TeleportTransition from(
		ServerLevel newLevel,
		Vec3 pos,
		Vec3 speed,
		float yRot,
		float xRot,
		float wRot,
		float vRot,
		Set<Relative> relatives,
		TeleportTransition.PostTeleportTransition postTeleportTransition
	) {
		return TeleportTransition4.from(newLevel, pos, speed, yRot, xRot, wRot, vRot, false, false, relatives, postTeleportTransition);
	}
}
