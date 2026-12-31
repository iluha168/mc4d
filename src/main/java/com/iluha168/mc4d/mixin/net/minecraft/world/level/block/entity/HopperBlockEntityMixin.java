package com.iluha168.mc4d.mixin.net.minecraft.world.level.block.entity;

import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.iluha168.mc4d.api.net.neoforged.neoforge.transfer.item.VanillaInventoryCodeHooks4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Mixin(HopperBlockEntity.class)
class HopperBlockEntityMixin extends BlockEntityMixin implements HopperMixin {
	@Shadow
	private static @Nullable Container getBlockContainer(Level level, BlockPos pos, BlockState state) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Overwrite
	@Deprecated
	private static @Nullable Container getContainerAt(Level level, BlockPos pos, BlockState state, double x, double y, double z) {
		throw Err4.arguments3(null);
	}
	@SuppressWarnings("DataFlowIssue")
	@Unique
	private static @Nullable Container getContainerAt(Level level, BlockPos pos, BlockState state, double x, double y, double z, double w) {
		Container result = getBlockContainer(level, pos, state);
		if (result == null) {
			result = getEntityContainer(level, x, y, z, w);
		}

		return result;
	}

	@Overwrite
	@Deprecated
	private static @Nullable Container getEntityContainer(Level level, double x, double y, double z) {
		throw Err4.arguments3(null);
	}
	@Unique
	private static @Nullable Container getEntityContainer(Level level, double x, double y, double z, double w) {
		List<Entity> entities = level.getEntities(
			(Entity) null,
			new AABB4(
				x - 0.5, y - 0.5, z - 0.5, w - 0.5,
				x + 0.5, y + 0.5, z + 0.5, w + 0.5
			),
			EntitySelector.CONTAINER_ENTITY_SELECTOR
		);
		return !entities.isEmpty() ? (Container)entities.get(level.getRandom().nextInt(entities.size())) : null;
	}

	@Overwrite
	@Deprecated
	private static net.neoforged.neoforge.transfer.item.ContainerOrHandler getContainerOrHandlerAt(Level level, BlockPos pos, BlockState state, double x, double y, double z, @Nullable Direction side) {
		throw Err4.arguments3(null);
	}
	@Unique
	private static net.neoforged.neoforge.transfer.item.ContainerOrHandler getContainerOrHandlerAt(Level level, BlockPos pos, BlockState state, double x, double y, double z, double w, @Nullable Direction side) {
		Container container = getBlockContainer(level, pos, state);
		if (container != null) {
			return new net.neoforged.neoforge.transfer.item.ContainerOrHandler(container, null);
		}
		var blockItemHandler = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, pos, state, null, side);
		if (blockItemHandler != null) {
			return new net.neoforged.neoforge.transfer.item.ContainerOrHandler(null, blockItemHandler);
		}
		return VanillaInventoryCodeHooks4.getEntityContainerOrHandler(level, x, y, z, w, side);
	}

	@Override
	public double getLevelW() {
		return this.worldPosition.getW() + 0.5;
	}
}
