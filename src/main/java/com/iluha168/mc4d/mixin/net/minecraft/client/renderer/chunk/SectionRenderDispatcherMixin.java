package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.chunk;

import com.iluha168.mc4d.api.net.minecraft.core.BlockPos4;
import com.iluha168.mc4d.api.net.minecraft.core.SectionPos4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SectionRenderDispatcher.class)
class SectionRenderDispatcherMixin {
	@Mixin(SectionRenderDispatcher.RenderSection.class)
	static class RenderSectionMixin {
		@Redirect(method = "<init>", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/SectionPos;asLong(III)J"
		))
		long init_asLong(int x, int y, int z) {
			return SectionPos4.asLong(x, y, z, z);
		}
		@Redirect(method = "<init>", at = @At(
			value = "NEW",
			target = "(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
		))
		BlockPos.MutableBlockPos init_mutablePos(int x, int y, int z) {
			return BlockPos4.MutableBlockPos.from(x, y, z, z);
		}

		@Redirect(method = "setSectionNode", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;set(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
		))
		BlockPos.MutableBlockPos setSectionNode_set(BlockPos.MutableBlockPos renderOrigin, int x, int y, int z, @Share("w") LocalIntRef w, @Local(argsOnly = true, name = "sectionNode") long sectionNode) {
			w.set(SectionPos.sectionToBlockCoord(SectionPos4.w(sectionNode)));
			return ((BlockPos4.MutableBlockPos) renderOrigin).set(x, y, z, w.get());
		}
		@Redirect(method = "setSectionNode", at = @At(
			value = "NEW",
			target = "(DDDDDD)Lnet/minecraft/world/phys/AABB;"
		))
		AABB setSectionNode_bb(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, @Share("w") LocalIntRef w) {
			return new AABB4(minX, minY, minZ, w.get(), maxX, maxY, maxZ, w.get() + SectionPos.SECTION_SIZE);
		}

		// TODO createVertexSorting when 4D renderer
	}
}
