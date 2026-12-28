package com.iluha168.mc4d.mixin.net.neoforged.neoforge.client.extensions;

import com.iluha168.mc4d.api.net.minecraft.world.phys.AABB4;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(IBlockEntityRendererExtension.class)
interface IBlockEntityRendererExtensionMixin {
	@Redirect(method = "getRenderBoundingBox", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/phys/AABB;INFINITE:Lnet/minecraft/world/phys/AABB;",
		opcode = Opcodes.GETSTATIC
	))
	default AABB getRenderBoundingBox_infinite() {
		return AABB4.INFINITE;
	}
}
