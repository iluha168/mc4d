package com.iluha168.mc4d.mixin.net.neoforged.neoforge.client.extensions;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(IBlockEntityRendererExtension.class)
interface IBlockEntityRendererExtensionMixin {
	@Redirect(method = "getRenderBoundingBox", at = @At(
		value = "NEW",
		target = "(DDDDDD)Lnet/minecraft/world/phys/AABB;"
	))
	default AABB getRenderBoundingBox_box(
		double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
		@Local(name = "pos") BlockPos pos
	) {
		// Basically swapping pos.getZ() for pos.getW() in the existing expression. All horizontal dimensions seem to have the same coefficients.
		final int swapZW = Vec4i.getW(pos) - pos.getZ();
		return new AABB4(
			minX, minY, minZ, minZ + swapZW,
			maxX, maxY, maxZ, maxZ + swapZW
		);
	}
	@Redirect(method = "getRenderBoundingBox", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/phys/AABB;INFINITE:Lnet/minecraft/world/phys/AABB;",
		opcode = Opcodes.GETSTATIC
	))
	default AABB getRenderBoundingBox_infinite() {
		return AABB4.INFINITE;
	}
	@Redirect(method = "getRenderBoundingBox", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"
	))
	default BlockPos getRenderBoundingBox_offset(BlockPos instance, int x, int y, int z) {
		return ((BlockPos4) instance).offset(x, y, z, z);
	}
	@Redirect(method = "getRenderBoundingBox", at = @At(
		value = "NEW",
		target = "(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/AABB;"
	))
	default AABB getRenderBoundingBox_block(BlockPos pos) {
		return new AABB4(pos);
	}
}
