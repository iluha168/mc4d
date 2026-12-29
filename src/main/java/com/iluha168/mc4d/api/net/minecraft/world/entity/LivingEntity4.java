package com.iluha168.mc4d.api.net.minecraft.world.entity;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Implemented by {@link net.minecraft.world.entity.LivingEntity}.
 */
public interface LivingEntity4 extends Entity4 {
	default float getWBodyRot() { throw Err4.unimplemented(); }

	default void knockback(double power, double xd, double zd, double wd, DamageSource source, float damage, boolean comesFromEffect) { throw Err4.unimplemented(); }
	default void knockback(double power, double xd, double zd, double wd, DamageSource source, float damage) { throw Err4.unimplemented(); }

	default void lerpHeadRotationStep(int lerpHeadSteps, double targetYHeadRot, double targetWHeadRot) { throw Err4.unimplemented(); }
}
