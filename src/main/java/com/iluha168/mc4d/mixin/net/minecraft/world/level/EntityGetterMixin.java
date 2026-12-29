package com.iluha168.mc4d.mixin.net.minecraft.world.level;

import com.iluha168.mc4d.api.net.minecraft.world.level.EntityGetter4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EntityGetter;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.function.Predicate;

@Mixin(EntityGetter.class)
interface EntityGetterMixin extends EntityGetter4 {
	@Overwrite
	@Deprecated
	default @Nullable Player getNearestPlayer(double x, double y, double z, double range, @Nullable Predicate<Entity> predicate) {
		throw Err4.arguments3("EntityGetter4#getNearestPlayer");
	}

	@Overwrite
	@Deprecated
	default @Nullable Player getNearestPlayer(double x, double y, double z, double maxDist, boolean filterOutCreative) {
		throw Err4.arguments3("EntityGetter4#getNearestPlayer");
	}

	@Overwrite
	@Deprecated
	default boolean hasNearbyAlivePlayer(double x, double y, double z, double range) {
		throw Err4.arguments3("EntityGetter4#hasNearbyAlivePlayer");
	}
}
