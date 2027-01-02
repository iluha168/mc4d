package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.entity;

import com.iluha168.mc4d.api.net.minecraft.world.entity.item.ItemEntity4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.RotationVec;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.Vec2;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LecternBlockEntity.class)
class LecternBlockEntityMixin {
	@Redirect(method = "createCommandSourceStack", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/phys/Vec2;ZERO:Lnet/minecraft/world/phys/Vec2;",
		opcode = Opcodes.GETSTATIC
	))
	Vec2 createCommandSourceStack() {
		return RotationVec.ZERO;
	}

	@Redirect(method = "preRemoveSideEffects", at = @At(
		value = "NEW",
		target = "(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/item/ItemEntity;"
	))
	ItemEntity preRemoveSideEffects(
		Level level, double x, double y, double z, ItemStack itemStack,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(name = "direction") Direction direction
	) {
		final float wo = 0.25F * direction.getStepW();
		return ItemEntity4.from(level, x, y, z, pos.getW() + 0.5 + wo, itemStack);
	}
}
