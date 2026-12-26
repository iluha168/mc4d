package com.iluha168.mc4d.mixin.net.minecraft.client.particle;

import com.iluha168.mc4d.api.net.minecraft.client.particle.Particle4;
import com.iluha168.mc4d.api.net.minecraft.client.particle.ParticleProvider4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FreezingParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FreezingParticle.class)
abstract class FreezingParticleMixin extends SingleQuadParticleMixin {
	@Override
	public void init_finish(double w, double xa, double ya, double za, double wa) {
		final double xd = this.xd;
		final double yd = this.yd;
		final double zd = this.zd;
		super.init_finish(w, xa, ya, za, wa);
		this.xd = xd;
		this.yd = yd;
		this.zd = zd;
		this.wd = (this.random.nextFloat() * 2.0F - 1.0F) * 0.01F;
	}

	@Definition(id = "zo", field = "Lnet/minecraft/client/particle/FreezingParticle;zo:D")
	@Definition(id = "z", field = "Lnet/minecraft/client/particle/FreezingParticle;z:D")
	@Expression("this.zo = this.z")
	@Inject(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tick_wo(CallbackInfo ci) {
		this.wo = this.w();
	}
	@Redirect(method = "tick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/particle/FreezingParticle;move(DDD)V"
	))
	void tick_move(FreezingParticle instance, double xa, double ya, double za) {
		((Particle4) instance).move(xa, ya, za, this.wd);
	}

	@Mixin(FreezingParticle.Provider.class)
	static abstract class ProviderMixin implements ParticleProvider<SimpleParticleType>, ParticleProvider4<SimpleParticleType> {
		@Override
		public @Nullable Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double w, double xAux, double yAux, double zAux, double wAux, RandomSource random) {
			final Particle particle = this.createParticle(options, level, x, y, z, xAux, yAux, zAux, random);
			//noinspection DataFlowIssue
			((Particle4) particle).init_finish(w, xAux, yAux, zAux, wAux);
			return particle;
		}
	}
}
