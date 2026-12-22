package com.iluha168.mc4d.mixin.net.minecraft.world.entity;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityTypes.class)
class EntityTypesMixin {
	@Definition(id = "passengerAttachments", method = "Lnet/minecraft/world/entity/EntityType$Builder;passengerAttachments([Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/entity/EntityType$Builder;")
	@Expression("?.passengerAttachments(?)")
	@ModifyArg(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static Vec3[] passengerAttachments(Vec3[] vec3s) {
		if (vec3s.length == 1) {
			vec3s[0] = new Vec4(vec3s[0].x, vec3s[0].y, vec3s[0].z, 0);
			return vec3s;
		}
		// HAPPY_GHAST: 6 seats.
		final Vec3[] result = new Vec3[vec3s.length + 2];
		for (int i = 0; i < vec3s.length; i++) {
			final Vec3 point = vec3s[i];
			result[i] = new Vec4(point.x, point.y, point.z, 0);
		}
		final double y = vec3s[0].y;
		final double horizontalRadius = Mth.absMax(vec3s[0].x, vec3s[0].z);
		result[vec3s.length] = new Vec4(0, y, 0, -horizontalRadius);
		result[vec3s.length + 1] = new Vec4(0, y, 0, horizontalRadius);
		return result;
	}
}
