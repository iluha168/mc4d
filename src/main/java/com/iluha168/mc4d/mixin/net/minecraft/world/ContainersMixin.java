package com.iluha168.mc4d.mixin.net.minecraft.world;

import com.iluha168.mc4d.api.net.minecraft.world.Containers4;
import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Containers.class)
class ContainersMixin implements Containers4 {
	@Overwrite
	@Deprecated
	private static void dropContents(Level level, double x, double y, double z, Container container) {
		throw Err4.arguments3(null);
	}
	@Unique
	private static void dropContents(Level level, double x, double y, double z, double w, Container container) {
		for (int i = 0; i < container.getContainerSize(); i++) {
			Containers4.dropItemStack(level, x, y, z, w, container.getItem(i));
		}
	}

	@Overwrite
	@Deprecated
	public static void dropItemStack(Level level, double x, double y, double z, ItemStack itemStack) {
		throw Err4.arguments3("Containers4#dropItemStack");
	}
}
