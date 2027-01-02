package com.iluha168.mc4d.mixin.net.minecraft.world.level.block;

import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.world.level.block.state.properties.BlockStateProperties4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
	@Shadow
	protected abstract void checkBurnOut(Level level, BlockPos pos, int chance, RandomSource random, int age, Direction face);

	@WrapOperation(method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/FireBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"
	))
	void registerDefaultState(FireBlock instance, BlockState state, Operation<Void> original) {
		original.call(instance, state
			.setValue(BlockStateProperties4.ANA, false)
			.setValue(BlockStateProperties4.KATA, false)
		);
	}

	@Inject(method = "tick", at = @At(
		value = "NEW",
		target = "()Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	void tick_checkBurnOut(
		BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci,
		@Local(name = "age") int age,
		@Local(name = "extra") int extra
	) {
		this.checkBurnOut(level, pos.ana(), 300 + extra, random, age, Direction4.KATA);
		this.checkBurnOut(level, pos.kata(), 300 + extra, random, age, Direction4.ANA);
	}
	@Definition(id = "zz", local = @Local(type = int.class, name = "zz"))
	@Expression("zz = @(-1)")
	@Inject(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tick_w(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci, @Share("ww") LocalIntRef ww) {
		ww.set(-1);
	}
	@Definition(id = "zz", local = @Local(type = int.class, name = "zz"))
	@Expression("zz = zz + @(1)")
	@ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	int tick_incrementW(int one, @Share("ww") LocalIntRef ww) {
		final int wwInc = ww.get() + 1;
		if (wwInc <= 1) {
			ww.set(wwInc);
			return 0;
		}
		ww.set(-1);
		return one;
	}
	@Definition(id = "zz", local = @Local(type = int.class, name = "zz"))
	@Expression("zz != 0")
	@ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
	boolean tick_if(boolean original, @Share("ww") LocalIntRef ww) {
		return original || ww.get() != 0;
	}
	@Redirect(method = "tick", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;setWithOffset(Lnet/minecraft/core/Vec3i;III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	BlockPos.MutableBlockPos tick_setWithOffset(BlockPos.MutableBlockPos testPos, Vec3i pos, int x, int y, int z, @Share("ww") LocalIntRef ww) {
		return testPos.setWithOffset(pos, x, y, z, ww.get());
	}

	@ModifyReturnValue(method = "isNearRain", at = @At("RETURN"))
	boolean isNearRain(boolean original, Level level, BlockPos testPos) {
		return original
			|| level.isRainingAt(testPos.ana())
			|| level.isRainingAt(testPos.kata());
	}

	@Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
	void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
		builder.add(BlockStateProperties4.ANA, BlockStateProperties4.KATA);
	}
}
