package com.iluha168.mc4d.mixin.net.minecraft.client.particle;

import com.iluha168.mc4d.api.net.minecraft.client.particle.ParticleProvider4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CampfireSmokeParticle.class)
abstract class CampfireSmokeParticleMixin extends SingleQuadParticleMixin {
	@Override
	public void init_finish(double w, double xa, double ya, double za, double wa) {
		super.init_finish(w);
		this.wd = wa;
	}

	@Definition(id = "zo", field = "Lnet/minecraft/client/particle/CampfireSmokeParticle;zo:D")
	@Definition(id = "z", field = "Lnet/minecraft/client/particle/CampfireSmokeParticle;z:D")
	@Expression("this.zo = this.z")
	@Inject(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tick_wo(CallbackInfo ci) {
		this.wo = this.w();
	}
	@Definition(id = "yd", field = "Lnet/minecraft/client/particle/CampfireSmokeParticle;yd:D")
	@Expression("this.yd = @(?)")
	@Inject(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tick_wd(CallbackInfo ci) {
		this.wd += this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1 : -1);
	}

	@Mixin(targets = {
		"net.minecraft.client.particle.CampfireSmokeParticle$CosyProvider",
		"net.minecraft.client.particle.CampfireSmokeParticle$SignalProvider",
	})
	static abstract class ProviderMixin implements ParticleProvider<SimpleParticleType>, ParticleProvider4<SimpleParticleType> {
		@Override
		public @Nullable Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double w, double xAux, double yAux, double zAux, double wAux, RandomSource random) {
			Particle particle = this.createParticle(options, level, x, y, z, xAux, yAux, zAux, random);
			//noinspection DataFlowIssue
			particle.init_finish(w, xAux, yAux, zAux, wAux);
			return particle;
		}
	}
}
