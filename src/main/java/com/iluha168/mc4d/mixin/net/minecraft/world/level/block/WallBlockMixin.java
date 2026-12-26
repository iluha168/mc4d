package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.world.level.block.state.properties.BlockStateProperties4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(WallBlock.class)
abstract class WallBlockMixin {
	@Shadow @Final private static Map<Direction, VoxelShape> TEST_SHAPES_WALL;

	@Shadow
	protected abstract boolean connectsTo(BlockState state, boolean faceSolid, Direction direction);

	@Shadow
	protected abstract boolean shouldRaisePost(BlockState state, BlockState topNeighbour, VoxelShape aboveShape);

	@Shadow
	protected abstract WallSide makeWallState(boolean connectsToSide, VoxelShape aboveShape, VoxelShape testShape);

	@Shadow
	private static boolean isConnected(BlockState state, Property<WallSide> northWall) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Definition(id = "PROPERTY_BY_DIRECTION", field = "Lnet/minecraft/world/level/block/WallBlock;PROPERTY_BY_DIRECTION:Ljava/util/Map;")
	@Expression("PROPERTY_BY_DIRECTION = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static Map<Direction, EnumProperty<WallSide>> PROPERTY_BY_DIRECTION(Map<Direction, EnumProperty<WallSide>> map) {
		final Map<Direction, EnumProperty<WallSide>> newMap = new HashMap<>(map);
		newMap.put(Direction4.ANA, BlockStateProperties4.ANA_WALL);
		newMap.put(Direction4.KATA, BlockStateProperties4.KATA_WALL);
		return newMap;
	}

	@ModifyArg(method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/WallBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"
	))
	BlockState init(BlockState state) {
		return state
			.setValue(BlockStateProperties4.ANA_WALL, WallSide.NONE)
			.setValue(BlockStateProperties4.KATA_WALL, WallSide.NONE);
	}

	@Redirect(method = "getStateForPlacement", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/WallBlock;updateShape(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ZZZZ)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState getStateForPlacement(
		WallBlock instance, LevelReader level, BlockState state, BlockPos topPos, BlockState topNeighbour,
		boolean north, boolean east, boolean south, boolean west,
		@Local(name = "pos") BlockPos pos
	) {
		final BlockPos4 pos4 = (BlockPos4) pos;
		final BlockPos anaPos = pos4.ana();
		final BlockPos kataPos = pos4.kata();
		final BlockState anaState = level.getBlockState(anaPos);
		final BlockState kataState = level.getBlockState(kataPos);
		return this.updateShape(
			level, state, topPos, topNeighbour, north, east, south, west,
			this.connectsTo(anaState, anaState.isFaceSturdy(level, anaPos, Direction4.KATA), Direction4.KATA),
			this.connectsTo(kataState, kataState.isFaceSturdy(level, kataPos, Direction4.ANA), Direction4.ANA)
		);
	}

	@Redirect(method = "topUpdate", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/WallBlock;updateShape(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ZZZZ)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState topUpdate(
		WallBlock instance, LevelReader level, BlockState state, BlockPos topPos, BlockState topNeighbour,
		boolean north, boolean east, boolean south, boolean west
	) {
		return this.updateShape(
			level, state, topPos, topNeighbour, north, east, south, west,
			isConnected(state, BlockStateProperties4.ANA_WALL),
			isConnected(state, BlockStateProperties4.KATA_WALL)
		);
	}

	@Redirect(method = "sideUpdate", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/WallBlock;updateShape(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ZZZZ)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState sideUpdate(
		WallBlock instance, LevelReader level, BlockState state, BlockPos topPos, BlockState topNeighbour,
		boolean north, boolean east, boolean south, boolean west,
		@Local(argsOnly = true, name = "neighbourPos") BlockPos neighbourPos,
		@Local(argsOnly = true, name = "neighbour") BlockState neighbour,
		@Local(argsOnly = true, name = "direction") Direction direction,
		@Local(name = "opposite") Direction opposite
	) {
		return this.updateShape(
			level, state, topPos, topNeighbour, north, east, south, west,
			direction == Direction4.ANA
				? this.connectsTo(neighbour, neighbour.isFaceSturdy(level, neighbourPos, opposite), opposite)
				: isConnected(state, BlockStateProperties4.ANA_WALL),
			direction == Direction4.KATA
				? this.connectsTo(neighbour, neighbour.isFaceSturdy(level, neighbourPos, opposite), opposite)
				: isConnected(state, BlockStateProperties4.KATA_WALL)
		);
	}

	@Overwrite
	@Deprecated
	private BlockState updateShape(
		LevelReader level, BlockState state, BlockPos topPos, BlockState topNeighbour,
		boolean north, boolean east, boolean south, boolean west
	) {
		throw Err4.arguments2("WallBlock#updateShape");
	}
	@Unique
	private BlockState updateShape(
		LevelReader level, BlockState state, BlockPos topPos, BlockState topNeighbour,
		boolean north, boolean east, boolean south, boolean west, boolean ana, boolean kata
	) {
		final VoxelShape aboveShape = (topNeighbour.is(BlockTags.WALL_SIDE_SHAPE_OVERRIDE)
			? topNeighbour.getShape(level, topPos)
			: topNeighbour.getCollisionShape(level, topPos)
		).getFaceShape(Direction.DOWN);
		final BlockState sidesUpdatedState = this.updateSides(state, north, east, south, west, ana, kata, aboveShape);
		return sidesUpdatedState.setValue(WallBlock.UP, this.shouldRaisePost(sidesUpdatedState, topNeighbour, aboveShape));
	}

	@Definition(id = "hasCorner", local = @Local(type = boolean.class, name = "hasCorner"))
	@Expression("hasCorner")
	@ModifyExpressionValue(method = "shouldRaisePost", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean shouldRaisePost_hasCorner(
		boolean hasCorner,
		@Local(argsOnly = true, name = "state") BlockState state,
		@Local(name = "southNone") boolean southNone,
		@Local(name = "westNone") boolean westNone,
		@Local(name = "eastNone") boolean eastNone,
		@Local(name = "northNone") boolean northNone
	) {
		final boolean anaNone = !isConnected(state, BlockStateProperties4.ANA_WALL);
		final boolean kataNone = !isConnected(state, BlockStateProperties4.KATA_WALL);
		if (anaNone != kataNone) return true;
		return hasCorner && (anaNone || northNone != southNone || westNone != eastNone);
	}
	@Definition(id = "hasHighWall", local = @Local(type = boolean.class, name = "hasHighWall"))
	@Expression("hasHighWall")
	@ModifyExpressionValue(method = "shouldRaisePost", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean shouldRaisePost_hasHighWall(boolean original, @Local(argsOnly = true, name = "state") BlockState state) {
		return original
			|| state.getValue(BlockStateProperties4.ANA_WALL) == WallSide.TALL
			&& state.getValue(BlockStateProperties4.KATA_WALL) == WallSide.TALL;
	}

	@Overwrite
	@Deprecated
	private BlockState updateSides(
		BlockState state,
		boolean northConnection, boolean eastConnection, boolean southConnection, boolean westConnection,
		VoxelShape aboveShape
	) {
		throw Err4.arguments2("WallBlock#updateSides");
	}
	@Unique
	private BlockState updateSides(
		BlockState state,
		boolean northConnection, boolean eastConnection, boolean southConnection, boolean westConnection,
		boolean anaConnection, boolean kataConnection,
		VoxelShape aboveShape
	) {
		return state
			.setValue(WallBlock.NORTH, this.makeWallState(northConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.NORTH)))
			.setValue(WallBlock.EAST, this.makeWallState(eastConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.EAST)))
			.setValue(WallBlock.SOUTH, this.makeWallState(southConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.SOUTH)))
			.setValue(WallBlock.WEST, this.makeWallState(westConnection, aboveShape, TEST_SHAPES_WALL.get(Direction.WEST)))
			.setValue(BlockStateProperties4.ANA_WALL, this.makeWallState(anaConnection, aboveShape, TEST_SHAPES_WALL.get(Direction4.ANA)))
			.setValue(BlockStateProperties4.KATA_WALL, this.makeWallState(kataConnection, aboveShape, TEST_SHAPES_WALL.get(Direction4.KATA)));
	}

	@Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
	void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
		builder.add(BlockStateProperties4.ANA_WALL, BlockStateProperties4.KATA_WALL);
	}

	// TODO rotate
	// TODO mirror
}
