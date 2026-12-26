package com.iluha168.mc4d.mixin.net.neoforged.neoforge.common.extensions;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.server.level.ServerLevel4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.IFluidExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(IFluidExtension.class)
interface IFluidExtensionMixin {
	@Redirect(method = "setItemMovement", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	default Vec3 setItemMovement(Vec3 instance, double x, double y, double z) {
		return ((Vec4) instance).add(x, y, z, z);
	}

	@Redirect(method = "onVaporize", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDDLnet/minecraft/network/protocol/game/ClientboundLevelParticlesPacket$RandomizationType;)I"
	))
	default int onVaporize(
		ServerLevel instance, ParticleOptions particle,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double speed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType,
		@Local(argsOnly = true, name = "pos") BlockPos pos
	) {
		return ((ServerLevel4) instance).sendParticles(
			particle,
			x, y, z, Vec4i.getW(pos),
			count,
			xDist, yDist, zDist, zDist,
			speed,
			randomizationType
		);
	}
}
