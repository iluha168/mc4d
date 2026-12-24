package com.iluha168.mc4d.mixin.net.minecraft.world.level;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

// TODO when 4D structures
@Mixin(StructureManager.class)
class StructureManagerMixin {
	@Inject(method = "startsForStructure(IILjava/util/function/Predicate;)Ljava/util/List;", at = @At("HEAD"), cancellable = true)
	void startsForStructure(int sectionX, int sectionZ, Predicate<Structure> matcher, CallbackInfoReturnable<List<StructureStart>> cir) {
		cir.setReturnValue(List.of());
	}

	@Inject(method = "startsForStructure(IILnet/minecraft/world/level/levelgen/structure/Structure;)Ljava/util/List;", at = @At("HEAD"), cancellable = true)
	void startsForStructure(int sectionX, int sectionZ, Structure structure, CallbackInfoReturnable<List<StructureStart>> cir) {
		cir.setReturnValue(List.of());
	}

	@Inject(method = "shouldGenerateStructures", at = @At("HEAD"), cancellable = true)
	void shouldGenerateStructures(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}

	@Inject(method = "getAllStructuresAt(III)Ljava/util/Map;", at = @At("HEAD"), cancellable = true)
	void getAllStructuresAt(int x, int y, int z, CallbackInfoReturnable<Map<Structure, LongSet>> cir) {
		cir.setReturnValue(Map.of());
	}
}
