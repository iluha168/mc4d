package com.iluha168.mc4d.api.net.minecraft.world.entity;

import net.minecraft.world.damagesource.DamageSource;

/**
 * Implemented by {@link net.minecraft.world.entity.LivingEntity}.
 */
public interface LivingEntity4 {
	float getWBodyRot();

	void knockback(double power, double xd, double zd, double wd, DamageSource source, float damage, boolean comesFromEffect);
	void knockback(double power, double xd, double zd, double wd, DamageSource source, float damage);

	void lerpHeadRotationStep(int lerpHeadSteps, double targetYHeadRot, double targetWHeadRot);
}
