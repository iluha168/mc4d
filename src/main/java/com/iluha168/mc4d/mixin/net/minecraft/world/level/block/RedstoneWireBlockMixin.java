package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelAccessor4;
import com.iluha168.mc4d.api.net.minecraft.world.level.block.state.properties.BlockStateProperties4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

@Mixin(RedstoneWireBlock.class)
class RedstoneWireBlockMixin {
	@Definition(id = "PROPERTY_BY_DIRECTION", field = "Lnet/minecraft/world/level/block/RedstoneWireBlock;PROPERTY_BY_DIRECTION:Ljava/util/Map;")
	@Expression("PROPERTY_BY_DIRECTION = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION(Map<Direction, EnumProperty<RedstoneSide>> map) {
		HashMap<Direction, EnumProperty<RedstoneSide>> total = new HashMap<>(map);
		total.put(Direction4.ANA, BlockStateProperties4.ANA_REDSTONE);
		total.put(Direction4.KATA, BlockStateProperties4.KATA_REDSTONE);
		return total;
	}

	@ModifyArg(method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/RedstoneWireBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"
	))
	BlockState registerDefaultState(BlockState state) {
		return state
			.setValue(BlockStateProperties4.ANA_REDSTONE, RedstoneSide.NONE)
			.setValue(BlockStateProperties4.KATA_REDSTONE, RedstoneSide.NONE);
	}

	@ModifyExpressionValue(method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/RedstoneWireBlock;defaultBlockState()Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState crossState(BlockState state) {
		return state
			.setValue(BlockStateProperties4.ANA_REDSTONE, RedstoneSide.SIDE)
			.setValue(BlockStateProperties4.KATA_REDSTONE, RedstoneSide.SIDE);
	}

	// This getConnectionState branch makes a redstone dust with exactly 1 SIDE connection impossible
	@Inject(method = "getConnectionState", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/state/properties/RedstoneSide;isConnected()Z",
		ordinal = 0
	))
	void getConnectionState_anaKataEmpty(
		BlockGetter level, BlockState state, BlockPos pos, CallbackInfoReturnable<BlockState> cir,
		@Share("ana") LocalBooleanRef ana,
		@Share("kata") LocalBooleanRef kata,
		@Share("anaKataEmpty") LocalBooleanRef anaKataEmpty
	) {
		ana.set(state.getValue(BlockStateProperties4.ANA_REDSTONE).isConnected());
		kata.set(state.getValue(BlockStateProperties4.KATA_REDSTONE).isConnected());
		anaKataEmpty.set(!ana.get() && !kata.get());
	}
	@Definition(id = "northSouthEmpty", local = @Local(type = boolean.class, name = "northSouthEmpty"))
	@Expression("northSouthEmpty")
	@ModifyExpressionValue(method = "getConnectionState", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean getConnectionState_northSouthEmpty(boolean original, @Share("anaKataEmpty") LocalBooleanRef anaKataEmpty) {
		return original && anaKataEmpty.get();
	}
	@Definition(id = "eastWestEmpty", local = @Local(type = boolean.class, name = "eastWestEmpty"))
	@Expression("eastWestEmpty")
	@ModifyExpressionValue(method = "getConnectionState", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean getConnectionState_eastWestEmpty(boolean original, @Share("anaKataEmpty") LocalBooleanRef anaKataEmpty) {
		return original && anaKataEmpty.get();
	}
	@Expression("return @(?)")
	@ModifyExpressionValue(method = "getConnectionState", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
	BlockState getConnectionState_w(
		BlockState state,
		@Share("ana") LocalBooleanRef ana,
		@Share("kata") LocalBooleanRef kata,
		@Local(name = "northSouthEmpty") boolean northSouthEmpty,
		@Local(name = "eastWestEmpty") boolean eastWestEmpty
	) {
		final boolean allOtherEmpty = northSouthEmpty && eastWestEmpty;
		if (!ana.get() && allOtherEmpty) {
			state = state.setValue(BlockStateProperties4.ANA_REDSTONE, RedstoneSide.SIDE);
		}
		if (!kata.get() && allOtherEmpty) {
			state = state.setValue(BlockStateProperties4.KATA_REDSTONE, RedstoneSide.SIDE);
		}
		return state;
	}

	@WrapMethod(method = "isCross")
	private static boolean isCross(BlockState state, Operation<Boolean> original) {
		return original.call(state)
			&& state.getValue(BlockStateProperties4.ANA_REDSTONE).isConnected()
			&& state.getValue(BlockStateProperties4.KATA_REDSTONE).isConnected();
	}

	@WrapMethod(method = "isDot")
	private static boolean isDot(BlockState state, Operation<Boolean> original) {
		return original.call(state)
			&& !state.getValue(BlockStateProperties4.ANA_REDSTONE).isConnected()
			&& !state.getValue(BlockStateProperties4.KATA_REDSTONE).isConnected();
	}

	@Redirect(method = "spawnParticlesAlongLine", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
	))
	private static void spawnParticlesAlongLine(
		Level level, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd,
		@Local(argsOnly = true, name = "pos") BlockPos pos,
		@Local(argsOnly = true, name = "side") Direction side,
		@Local(argsOnly = true, name = "along") Direction along,
		@Local(name = "sideOfBlock") float sideOfBlock,
		@Local(name = "positionOnLine") float positionOnLine
	) {
		final double w = 0.5 + sideOfBlock * Direction4.as(side).getStepW() + positionOnLine * Direction4.as(along).getStepW();
		((LevelAccessor4) level).addParticle(particle, x, y, z, Vec4i.getW(pos) + w, xd, yd, zd, 0.0);
	}

	// TODO rotate
	// TODO mirror

	@Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
	void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
		builder.add(BlockStateProperties4.ANA_REDSTONE, BlockStateProperties4.KATA_REDSTONE);
	}
}
