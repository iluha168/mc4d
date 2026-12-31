package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.entity;

import com.iluha168.mc4d.api.net.minecraft.world.level.block.entity.Hopper4;
import net.minecraft.world.level.block.entity.Hopper;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Hopper.class)
public interface HopperMixin extends Hopper4 {
}
