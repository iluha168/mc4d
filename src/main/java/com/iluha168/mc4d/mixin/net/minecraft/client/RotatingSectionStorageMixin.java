package com.iluha168.mc4d.mixin.net.minecraft.client;

import com.iluha168.mc4d.api.net.minecraft.client.RotatingSectionStorage4;
import com.iluha168.mc4d.api.net.minecraft.core.SectionPos4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.client.RotatingSectionStorage;
import net.minecraft.core.SectionPos;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RotatingSectionStorage.class)
class RotatingSectionStorageMixin<T extends RotatingSectionStorage.Value> implements RotatingSectionStorage4<T> {
	@Shadow @Final private RotatingSectionStorage.Node<T>[] nodes;
	@Shadow @Final private int radius;
	@Shadow @Final private int minY;
	@Shadow @Final private int maxY;
	@Shadow @Final private int sectionGridSizeY;
	@Shadow @Final private int sectionGridSizeXZ; // W too
	@Shadow private SectionPos centerSectionPos;

	@Redirect(method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;of(III)Lnet/minecraft/core/SectionPos;"
	))
	SectionPos init_centerSectionPos(int x, int y, int z) {
		return SectionPos4.of(x, y, z, z);
	}
	@Definition(id = "totalSections", local = @Local(type = int.class, name = "totalSections"))
	@Expression("totalSections = @(?)")
	@ModifyExpressionValue(method = "<init>", at = @At("MIXINEXTRAS:EXPRESSION"))
	int init_totalSections(int size3D) {
		return size3D * this.sectionGridSizeXZ;
	}
	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = z + @(1)")
	@ModifyExpressionValue(method = "<init>", at = @At("MIXINEXTRAS:EXPRESSION"))
	int init_incrementW(int one, @Share("w") LocalIntRef w) {
		w.set(w.get() + 1);
		if (w.get() < this.sectionGridSizeXZ) return 0;
		w.set(0);
		return 1;
	}
	@Redirect(method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/RotatingSectionStorage;getSectionIndex(III)I"
	))
	int init_getSectionIndex(RotatingSectionStorage<T> This, int x, int y, int z, @Share("w") LocalIntRef w) {
		return this.getSectionIndex(x, y, z, w.get());
	}
	@Redirect(method = "<init>", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;asLong(III)J"
	))
	long init_asLong(int x, int y, int z, @Share("w") LocalIntRef w) {
		return SectionPos4.asLong(x, y, z, w.get());
	}

	@Definition(id = "lowestZ", local = @Local(type = int.class, name = "lowestZ"))
	@Expression("lowestZ = ?")
	@Inject(method = "repositionCenter", at = @At("MIXINEXTRAS:EXPRESSION"))
	void repositionCenter_lowestW(SectionPos newCenterSectionPos, CallbackInfoReturnable<Boolean> cir, @Share("lowestW") LocalIntRef lowestW) {
		lowestW.set(((SectionPos4) newCenterSectionPos).w() - this.radius);
	}
	@Definition(id = "gridZ", local = @Local(type = int.class, name = "gridZ"))
	@Expression("gridZ = @(0)")
	@Inject(method = "repositionCenter", at = @At("MIXINEXTRAS:EXPRESSION"))
	void repositionCenter_gridW(SectionPos newCenterSectionPos, CallbackInfoReturnable<Boolean> cir, @Share("gridW") LocalIntRef gridW) {
		gridW.set(0);
	}
	// This does apply properly, IDE is lying.
	@Definition(id = "gridZ", local = @Local(type = int.class, name = "gridZ"))
	@Expression("gridZ = gridZ + @(1)")
	@ModifyExpressionValue(method = "repositionCenter", at = @At("MIXINEXTRAS:EXPRESSION"))
	int repositionCenter_incrementGridW(int one, @Share("gridW") LocalIntRef gridW) {
		gridW.set(gridW.get() + 1);
		if (gridW.get() < this.sectionGridSizeXZ) return 0;
		gridW.set(0);
		return 1;
	}
	@Definition(id = "newSectionZ", local = @Local(type = int.class, name = "newSectionZ"))
	@Expression("newSectionZ = @(?)")
	@Inject(method = "repositionCenter", at = @At("MIXINEXTRAS:EXPRESSION"))
	void repositionCenter_newSectionW(
		SectionPos newCenterSectionPos, CallbackInfoReturnable<Boolean> cir,
		@Share("lowestW") LocalIntRef lowestW,
		@Share("newSectionW") LocalIntRef newSectionW,
		@Share("gridW") LocalIntRef gridW
	) {
		newSectionW.set(lowestW.get() + Math.floorMod(gridW.get() - lowestW.get(), this.sectionGridSizeXZ));
	}
	@Redirect(method = "repositionCenter", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/RotatingSectionStorage;getSectionIndex(III)I"
	))
	int repositionCenter_getSectionIndex(RotatingSectionStorage<T> This, int x, int y, int z, @Share("gridW") LocalIntRef gridW) {
		return this.getSectionIndex(x, y, z, gridW.get());
	}
	@Redirect(method = "repositionCenter", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/SectionPos;asLong(III)J"
	))
	long repositionCenter_asLong(int x, int y, int z, @Share("newSectionW") LocalIntRef newSectionW) {
		return SectionPos4.asLong(x, y, z, newSectionW.get());
	}

	@Redirect(method = "getValue(J)Lnet/minecraft/client/RotatingSectionStorage$Value;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/RotatingSectionStorage;getValue(III)Lnet/minecraft/client/RotatingSectionStorage$Value;"
	))
	RotatingSectionStorage.@Nullable Value getValue(RotatingSectionStorage<T> This, int sectionX, int sectionY, int sectionZ, @Local(argsOnly = true, name = "sectionNode") long sectionNode) {
		return this.getValue(sectionX, sectionY, sectionZ, SectionPos4.w(sectionNode));
	}

	@Overwrite
	@Deprecated
	public @Nullable T getValue(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3("RotatingSectionStorage4#getValue");
	}
	@Override
	public @Nullable T getValue(int sectionX, int sectionY, int sectionZ, int sectionW) {
		if (!this.containsSection(sectionX, sectionY, sectionZ, sectionW)) {
			return null;
		}
		final int y = sectionY - this.minY;
		final int x = Math.floorMod(sectionX, this.sectionGridSizeXZ);
		final int z = Math.floorMod(sectionZ, this.sectionGridSizeXZ);
		final int w = Math.floorMod(sectionW, this.sectionGridSizeXZ);
		return this.nodes[this.getSectionIndex(x, y, z, w)].value();
	}

	@Overwrite
	@Deprecated
	private boolean containsSection(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3(null);
	}
	@Unique
	private boolean containsSection(int sectionX, int sectionY, int sectionZ, int sectionW) {
		return sectionY >= this.minY && sectionY <= this.maxY
			&& Math.abs(sectionX - this.centerSectionPos.x()) <= this.radius
			&& Math.abs(sectionZ - this.centerSectionPos.z()) <= this.radius
			&& Math.abs(sectionW - ((SectionPos4) this.centerSectionPos).w()) <= this.radius;
	}

	@Overwrite
	@Deprecated
	private int getSectionIndex(int x, int y, int z) {
		throw Err4.arguments3(null);
	}
	@Unique
	private int getSectionIndex(int x, int y, int z, int w) {
		return ((w * this.sectionGridSizeXZ + z) * this.sectionGridSizeY + y) * this.sectionGridSizeXZ + x;
	}
}
