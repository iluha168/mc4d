package com.iluha168.mc4d.mixin.net.minecraft.world.item;

import com.iluha168.mc4d.api.net.minecraft.server.level.ServerLevel4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(JukeboxSongPlayer.class)
class JukeboxSongPlayerMixin {
	@Redirect(method = "spawnMusicParticles", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	Vec3 spawnMusicParticles_add(Vec3 instance, double x, double y, double z) {
		return ((Vec4) instance).add(x, y, z, z);
	}
	@Redirect(method = "spawnMusicParticles", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"
	))
	int spawnMusicParticles_sendParticles(
		ServerLevel instance, ParticleOptions particle, double x, double y, double z,
		int count, double xDist, double yDist, double zDist, double speed,
		@Local(name = "pos") Vec3 pos
	) {
		return ((ServerLevel4) instance).sendParticles(particle, x, y, z, ((Vec4) pos).w, count, xDist, yDist, zDist, zDist, speed);
	}
}
