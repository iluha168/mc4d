package com.iluha168.mc4d.mixin.net.minecraft.client.particle;

import com.iluha168.mc4d.api.net.minecraft.client.particle.Particle4;
import com.iluha168.mc4d.api.net.minecraft.client.particle.ParticleProvider4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelAccessor4;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.GeyserEruptionParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.GeyserParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GeyserEruptionParticle.class)
abstract class GeyserEruptionParticleMixin extends ParticleMixin {
	@Unique private double wa;

	@Override
	public void init_finish(double w, double xa, double ya, double za, double wa) {
		super.init_finish(w);
		this.wa = wa;
	}

	@Redirect(method = "tick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	void tick(ClientLevel instance, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd) {
		((LevelAccessor4) instance).addParticle(particle, x, y, z, this.w(), xd, yd, zd, this.wa);
	}

	@Mixin(GeyserEruptionParticle.Provider.class)
	abstract static class ProviderMixin implements ParticleProvider<GeyserParticleOptions>, ParticleProvider4<GeyserParticleOptions> {
		@Override
		public @Nullable Particle createParticle(GeyserParticleOptions options, ClientLevel level, double x, double y, double z, double w, double xAux, double yAux, double zAux, double wAux, RandomSource random) {
			final Particle particle = this.createParticle(options, level, x, y, z, xAux, yAux, zAux, random);
			//noinspection DataFlowIssue
			((Particle4) particle).init_finish(w, xAux, yAux, zAux, wAux);
			return particle;
		}
	}
}
