package com.iluha168.mc4d.mixin.net.minecraft.client.particle;

import com.iluha168.mc4d.api.net.minecraft.client.particle.Particle4;
import com.iluha168.mc4d.api.net.minecraft.client.particle.ParticleProvider4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.GeyserBaseParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.GeyserBaseParticleOptions;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GeyserBaseParticle.class)
abstract class GeyserBaseParticleMixin extends BaseAshSmokeParticleMixin {
	@Unique private float burstImpulse;

	@Inject(method = "<init>", at = @At("TAIL"))
	void init(CallbackInfo ci, @Local(name = "burstImpulse") float burstImpulse) {
		this.burstImpulse = burstImpulse;
	}
	@Override
	public void init_finish(double w, double xa, double ya, double za, double wa) {
		this.init_finish(w, this.burstImpulse, this.burstImpulse, this.burstImpulse, this.burstImpulse, xa, ya, za, wa);
		this.yd = Math.abs(this.yd);
	}

	@Mixin(GeyserBaseParticle.Provider.class)
	abstract static class ProviderMixin implements ParticleProvider<GeyserBaseParticleOptions>, ParticleProvider4<GeyserBaseParticleOptions> {
		@Override
		public @Nullable Particle createParticle(GeyserBaseParticleOptions options, ClientLevel level, double x, double y, double z, double w, double xAux, double yAux, double zAux, double wAux, RandomSource random) {
			final Particle particle = this.createParticle(options, level, x, y, z, xAux, yAux, zAux, random);
			final double randomW = w + (random.nextFloat() - 0.5F) * 0.5F;
			//noinspection DataFlowIssue
			((Particle4) particle).init_finish(randomW, xAux, yAux, zAux, wAux);
			return particle;
		}
	}
}
