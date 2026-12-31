package com.iluha168.mc4d.mixin.net.minecraft.client.resources.sounds;

import com.iluha168.mc4d.api.net.minecraft.client.resources.sounds.SoundInstance4;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SoundInstance.class)
public interface SoundInstanceMixin extends SoundInstance4 {
}
