package com.iluha168.mc4d.mixin.net.minecraft.server.level;

import com.iluha168.mc4d.api.net.minecraft.server.level.ChunkMap4;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DistanceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(DistanceManager.class)
class DistanceManagerMixin {
	@ModifyConstant(method = "<init>", constant = @Constant(intValue = ChunkMap.MAX_VIEW_DISTANCE))
	private int playerTicketManager(int maxDistance) {
		return ChunkMap4.MAX_VIEW_DISTANCE;
	}
}
