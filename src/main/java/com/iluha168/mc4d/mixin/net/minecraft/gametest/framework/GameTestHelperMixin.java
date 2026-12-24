package com.iluha168.mc4d.mixin.net.minecraft.gametest.framework;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.gametest.framework.GameTestHelper4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GameTestHelper.class)
abstract class GameTestHelperMixin implements GameTestHelper4 {
	@Shadow
	public abstract void pullLever(BlockPos leverPos);

	// TODO spawnItem
	// TODO spawnItem
	// TODO spawnItem
	// TODO despawnItem

	// TODO spawn
	// TODO spawnEntity
	// TODO spawnEntity
	// TODO spawnMob
	// TODO spawnMob
	// TODO findOneEntity
	// TODO findClosestEntity
	// TODO findEntities
	// TODO findEntities
	// TODO spawn
	// TODO spawn
	// TODO spawnWithNoFreeWill
	// TODO spawnWithNoFreeWill
	// TODO moveTo
	// TODO moveTo
	// TODO pressButton
	// TODO rotateEntityWithTest

	@Overwrite
	@Deprecated
	public void pullLever(int x, int y, int z) {
		throw Err4.arguments3("GameTestHelper4#pullLever");
	}
	@Override
	public void pullLever(int x, int y, int z, int w) {
		this.pullLever(BlockPos4.from(x, y, z, w));
	}

	// TODO placeBlock
	// TODO setBlock
	// TODO setBlock
	// TODO useItemOnBlock
	// TODO assertBlockPresent
	// TODO assertBlockPresent
	// TODO assertBlockPresent
	// TODO assertBlockNotPresent
	// TODO succeedWhenBlockPresent
	// TODO assertEntityPresent
	// TODO assertEntityPresent
	// TODO getEntities
	// TODO assertEntityInstancePresent
	// TODO assertEntityInstancePresent
	// TODO assertItemEntityCountIs
	// TODO assertItemEntityPresent
	// TODO assertItemEntityNotPresent
	// TODO assertEntityNotPresent
	// TODO assertEntityNotPresent
	// TODO assertEntityTouching
	// TODO assertEntityNotTouching
	// TODO assertEntityData
	// TODO assertEntityData
	// TODO assertEntityIsHolding
	// TODO assertEntityInventoryContains
	// TODO assertSameBlockStates
	// TODO succeedWhenEntityPresent
	// TODO succeedWhenEntityNotPresent
	// TODO tickPrecipitation
	// TODO getHeight
	// TODO absoluteAABB
	// TODO relativeAABB
	// TODO getRelativeBounds
	// TODO forEveryBlockInStructure
	// TODO setBiome
}
