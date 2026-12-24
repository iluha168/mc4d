package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.sounds;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.AmbientDesertBlockSoundsPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AmbientDesertBlockSoundsPlayer.class)
class AmbientDesertBlockSoundsPlayerMixin {
	@Redirect(method = { "playAmbientSandSounds", "playAmbientDeadBushSounds" }, at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"
	))
	private static void playAmbientSandSounds(
		Level instance, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, boolean distanceDelay,
		@Local(argsOnly = true, name = "pos") BlockPos pos
	) {
		((Level4) instance).playLocalSound(x, y, z, Vec4i.getW(pos), sound, source, volume, pitch, distanceDelay);
	}

	@ModifyConstant(method = "shouldPlayAmbientSandSound", constant = @Constant(intValue = 4))
	private static int shouldPlayAmbientSandSound_horizontalDirections(int original) {
		return Direction.Plane.HORIZONTAL.length();
	}
}
