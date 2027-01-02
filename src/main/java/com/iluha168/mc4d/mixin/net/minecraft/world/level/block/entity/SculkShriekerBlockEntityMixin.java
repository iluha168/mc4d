package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.entity;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SculkShriekerBlockEntity.class)
class SculkShriekerBlockEntityMixin {
	@Shadow
	@Final
	private static int WARNING_SOUND_RADIUS;

	@Redirect(method = "playWardenReplySound", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
	))
	void playWardenReplySound(
		Level level, Entity except, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch,
		@Local(name = "pos") BlockPos pos,
		@Local(name = "random") RandomSource random
	) {
		final int w = pos.getW() + Mth.randomBetweenInclusive(random, -WARNING_SOUND_RADIUS, WARNING_SOUND_RADIUS);
		level.playSound(except, x, y, z, w, sound, source, volume, pitch);
	}
}
