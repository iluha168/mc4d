package com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.structure;

import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Direction;
import net.minecraft.util.DevUtil;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Implemented by {@link BoundingBox}.
 */
public interface BoundingBox4 {
	static BoundingBox from(int minX, int minY, int minZ, int minW, int maxX, int maxY, int maxZ, int maxW) {
		if (maxW < minW) {
			DevUtil.logAndPauseIfInIde("Invalid bounding box data, inverted bounds");
			int tmp = minW;
			minW = maxW;
			maxW = tmp;
		}

		BoundingBox bb = new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
		bb.setMinW(minW);
		bb.setMaxW(maxW);
		return bb;
	}

	default int minW() { throw Err4.unimplemented(); }
	default int maxW() { throw Err4.unimplemented(); }
	default void setMinW(int minW) { throw Err4.unimplemented(); }
	default void setMaxW(int maxW) { throw Err4.unimplemented(); }

	static BoundingBox orientBox(
		int footX, int footY, int footZ, int footW,
		int offX, int offY, int offZ, int offW,
		int sizeX, int sizeY, int sizeZ, int sizeW,
		Direction direction
	) {
		// Ambiguous in 4D, but what can we do?
		if (direction == Direction4.ANA) return BoundingBox4.from(
			footX + offX,
			footY + offY,
			footZ + offW,
			footW + offZ,
			footX + sizeX - 1 + offX,
			footY + sizeY - 1 + offY,
			footZ + sizeW - 1 + offW,
			footW + sizeZ - 1 + offZ
		);
		if (direction == Direction4.KATA) return BoundingBox4.from(
			footX + offX,
			footY + offY,
			footZ + offW,
			footW - sizeZ + 1 + offZ,
			footX + sizeX - 1 + offX,
			footY + sizeY - 1 + offY,
			footZ + sizeW - 1 + offW,
			footW + offZ
		);
		return switch (direction) {
			case Direction.NORTH -> BoundingBox4.from(
				footX + offX,
				footY + offY,
				footZ - sizeZ + 1 + offZ,
				footW + offW,
				footX + sizeX - 1 + offX,
				footY + sizeY - 1 + offY,
				footZ + offZ,
				footW + sizeW - 1 + offW
			);
			case Direction.WEST -> BoundingBox4.from(
				footX - sizeZ + 1 + offZ,
				footY + offY,
				footZ + offX,
				footW + offW,
				footX + offZ,
				footY + sizeY - 1 + offY,
				footZ + sizeX - 1 + offX,
				footW + sizeW - 1 + offW
			);
			case Direction.EAST -> BoundingBox4.from(
				footX + offZ,
				footY + offY,
				footZ + offX,
				footW + offW,
				footX + sizeZ - 1 + offZ,
				footY + sizeY - 1 + offY,
				footZ + sizeX - 1 + offX,
				footW + sizeW - 1 + offW
			);
			default /* SOUTH and vertical */ -> BoundingBox4.from(
				footX + offX,
				footY + offY,
				footZ + offZ,
				footW + offW,
				footX + sizeX - 1 + offX,
				footY + sizeY - 1 + offY,
				footZ + sizeZ - 1 + offZ,
				footW + sizeW - 1 + offW
			);
		};
	}

	default boolean intersects(int minX, int minY, int minZ, int minW, int maxX, int maxY, int maxZ, int maxW) { throw Err4.unimplemented(); }
	/** {@link BoundingBox#intersects(int, int, int, int)} */
	default boolean intersects4(int minX, int minZ, int minW, int maxX, int maxZ, int maxW) { throw Err4.unimplemented(); }

	default BoundingBox move(int dx, int dy, int dz, int dw) { throw Err4.unimplemented(); }
	default BoundingBox moved(int dx, int dy, int dz, int dw) { throw Err4.unimplemented(); }

	default BoundingBox inflatedBy(int inflateX, int inflateY, int inflateZ, int inflateW) { throw Err4.unimplemented(); }

	default boolean isInside(int x, int y, int z, int w) { throw Err4.unimplemented(); }

	default int getWSpan() { throw Err4.unimplemented(); }
}
