package com.iluha168.mc4d.mixin.net.minecraft.client.particle;

import com.iluha168.mc4d.api.net.minecraft.client.particle.Particle4;
import com.iluha168.mc4d.api.net.minecraft.client.particle.ParticleProvider4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.GeyserPlumeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.GeyserParticleOptions;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GeyserPlumeParticle.class)
abstract class GeyserPlumeParticleMixin extends SingleQuadParticleMixin {
	@Unique private float horizontalSprayW;

	@Override
	public void init_finish(double w, double xa, double ya, double za, double wa) {
		super.init_finish(w, xa, ya, za, wa);
		this.yd = 0.0;
		this.horizontalSprayW = (this.level.getRandom().nextFloat() - 0.5F) * 0.2F;
	}

	@Inject(method = "tick", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/client/particle/GeyserPlumeParticle;zd:D",
		opcode = Opcodes.PUTFIELD
	))
	void tick(CallbackInfo ci, @Local(name = "yProgressLinear") double yProgressLinear) {
		this.wd = yProgressLinear * this.horizontalSprayW;
	}

	@Mixin(GeyserPlumeParticle.Provider.class)
	abstract static class ProviderMixin implements ParticleProvider<GeyserParticleOptions>, ParticleProvider4<GeyserParticleOptions> {
		@Override
		public @Nullable Particle createParticle(GeyserParticleOptions options, ClientLevel level, double x, double y, double z, double w, double xAux, double yAux, double zAux, double wAux, RandomSource random) {
			final Particle particle = this.createParticle(options, level, x, y, z, xAux, yAux, zAux, random);
			final double randomW = w + (random.nextFloat() - 0.5F) * 0.2F;
			//noinspection DataFlowIssue
			((Particle4) particle).init_finish(randomW, xAux, yAux, zAux, wAux);
			return particle;
		}
	}
}
