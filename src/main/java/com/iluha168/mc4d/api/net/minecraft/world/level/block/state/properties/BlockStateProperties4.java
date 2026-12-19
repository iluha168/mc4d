package com.iluha168.mc4d.api.net.minecraft.world.level.block.state.properties;

import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * Implemented by {@link net.minecraft.world.level.block.state.properties.BlockStateProperties}.
 */
// TODO additional properties for SIDE_CHAIN_PART, CHEST_TYPE, DOOR_HINGE, STAIRS_SHAPE
public interface BlockStateProperties4 {
	BooleanProperty ANA = BooleanProperty.create("ana");
	BooleanProperty KATA = BooleanProperty.create("kata");

	// TODO use these
	EnumProperty<WallSide> ANA_WALL = EnumProperty.create("ana", WallSide.class);
	EnumProperty<WallSide> KATA_WALL = EnumProperty.create("kata", WallSide.class);

	EnumProperty<RedstoneSide> ANA_REDSTONE = EnumProperty.create("ana", RedstoneSide.class);
	EnumProperty<RedstoneSide> KATA_REDSTONE = EnumProperty.create("kata", RedstoneSide.class);
}
