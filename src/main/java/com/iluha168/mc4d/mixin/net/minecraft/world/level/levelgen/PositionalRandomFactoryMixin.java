package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen;

import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.PositionalRandomFactory4;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PositionalRandomFactory.class)
interface PositionalRandomFactoryMixin extends PositionalRandomFactory4 {
}
