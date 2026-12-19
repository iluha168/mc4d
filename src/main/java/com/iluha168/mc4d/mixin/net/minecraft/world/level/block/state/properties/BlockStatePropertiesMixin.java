package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.state.properties;

import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.world.level.block.state.properties.BlockStateProperties4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.lib.apache.commons.ArrayUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BlockStateProperties.class)
class BlockStatePropertiesMixin implements BlockStateProperties4 {
	// TODO? HAS_BOTTLE_3 for tetrahedral brewing stand

	@Definition(id = "HORIZONTAL_AXIS", field = "Lnet/minecraft/world/level/block/state/properties/BlockStateProperties;HORIZONTAL_AXIS:Lnet/minecraft/world/level/block/state/properties/EnumProperty;")
	@Expression("HORIZONTAL_AXIS = @(?)")
	@ModifyArg(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"), index = 2)
	private static Enum<Direction.Axis>[] HORIZONTAL_AXIS(Enum<Direction.Axis>[] enums) {
		return ArrayUtils.addAll(enums, Direction4.Axis.W);
	}

	@Definition(id = "FACING", field = "Lnet/minecraft/world/level/block/state/properties/BlockStateProperties;FACING:Lnet/minecraft/world/level/block/state/properties/EnumProperty;")
	@Expression("FACING = @(?)")
	@ModifyArg(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"), index = 2)
	private static Enum<Direction>[] FACING(Enum<Direction>[] enums) {
		return ArrayUtils.addAll(enums, Direction4.KATA, Direction4.ANA);
	}

	@Definition(id = "create", method = "Lnet/minecraft/world/level/block/state/properties/IntegerProperty;create(Ljava/lang/String;II)Lnet/minecraft/world/level/block/state/properties/IntegerProperty;")
	@Definition(id = "FLOWER_AMOUNT", field = "Lnet/minecraft/world/level/block/state/properties/BlockStateProperties;FLOWER_AMOUNT:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;")
	@Expression("FLOWER_AMOUNT = @(create(?, ?, ?))")
	@ModifyArg(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"), index = 2)
	private static int flowerAmount(int constant) {
		return 8; // 2^3, double the petals per each horizontal dimension
	}

	@Definition(id = "create", method = "Lnet/minecraft/world/level/block/state/properties/IntegerProperty;create(Ljava/lang/String;II)Lnet/minecraft/world/level/block/state/properties/IntegerProperty;")
	@Definition(id = "SEGMENT_AMOUNT", field = "Lnet/minecraft/world/level/block/state/properties/BlockStateProperties;SEGMENT_AMOUNT:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;")
	@Expression("SEGMENT_AMOUNT = @(create(?, ?, ?))")
	@ModifyArg(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"), index = 2)
	private static int segmentAmount(int constant) {
		return 8; // 2^3, double the segments per each horizontal dimension
	}

	// TODO ORIENTATION
	// TODO RAIL_SHAPE
	// TODO RAIL_SHAPE_STRAIGHT
	// TODO CANDLES
	// TODO EGGS
	// TODO PICKLES
	// TODO another ROTATION_16?
	// TODO? up to SLOT_17_OCCUPIED for chiseled bookshelves
}
