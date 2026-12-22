package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.entity;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelAccessor4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.PotentSulfurBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PotentSulfurBlockEntity.class)
class PotentSulfurBlockEntityMixin extends BlockEntityMixin {
	@Redirect(method = "lambda$static$3", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"
	))
	private static void CLIENT_GEYSER_PLUME_TICKER(
		Level instance, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean distanceDelay,
		@Local(name = "sourceBlock") BlockPos sourceBlock
	) {
		((Level4) instance).playLocalSound(x, y, z, Vec4i.getW(sourceBlock) + 0.5, sound, source, volume, pitch, distanceDelay);
	}

	@Redirect(method = "lambda$static$5", at = @At(
		value = "NEW",
		target = "(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB LAUNCH_ENTITY_TICKER_AABB(BlockPos pos) {
		return new AABB4(pos);
	}
	@Redirect(method = "lambda$static$5", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;expandTowards(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB LAUNCH_ENTITY_TICKER_expandTowards(AABB instance, double xa, double ya, double za) {
		return ((AABB4) instance).expandTowards(xa, ya, za, za);
	}
	@Redirect(method = "lambda$static$5", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/world/phys/Vec3;"
	))
	private static Vec3 LAUNCH_ENTITY_TICKER_addDeltaMovement(double x, double y, double z) {
		return new Vec4(x, y, z, z);
	}

	@Redirect(method = "getNearbyLivingEntities", at = @At(
		value = "NEW",
		target = "(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB getNearbyLivingEntities_AABB(BlockPos pos) {
		return new AABB4(pos);
	}
	@Redirect(method = "getNearbyLivingEntities", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"
	))
	private static AABB getNearbyLivingEntities_inflate(AABB instance, double xAdd, double yAdd, double zAdd) {
		return ((AABB4) instance).inflate(xAdd, yAdd, zAdd, zAdd);
	}

	@Redirect(method = "spawnGeyserParticle", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	private static void spawnGeyserParticle(
		Level instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "sourcePos") BlockPos sourcePos
	) {
		((LevelAccessor4) instance).addParticle(particle, x, y, z, Vec4i.getW(sourcePos) + 0.5, xd, yd, zd, zd);
	}

	@Redirect(method = "spawnNoxiousGasCloudParticle", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	private static void spawnNoxiousGasCloudParticle(
		Level instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "pos") Vec3 pos
	) {
		((LevelAccessor4) instance).addParticle(particle, x, y, z, ((Vec4) pos).w, xd, yd, zd, zd);
	}
}
