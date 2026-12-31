package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PotentSulfurBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PotentSulfurBlock.class)
class PotentSulfurBlockMixin {
	@Overwrite
	@Deprecated
	private static void spawnBubbleParticlesAt(Level level, RandomSource random, double x, double y, double z) {
		throw Err4.arguments3(null);
	}
	@Unique
	private static void spawnBubbleParticlesAt(Level level, RandomSource random, double x, double y, double z, double w) {
		level.addAlwaysVisibleParticle(
			ParticleTypes.SULFUR_BUBBLES,
			x + random.nextFloat(), y + random.nextFloat(), z + random.nextFloat(), w + random.nextFloat(),
			0.0, 0.0, 0.0, 0.0
		);
	}
}
