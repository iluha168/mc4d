package com.iluha168.mc4d.mixin.net.minecraft.client.gui.components.debug;

import com.iluha168.mc4d.MC4D;
import com.iluha168.mc4d.api.net.minecraft.core.Direction4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.lib.apache.commons.ArrayUtils;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryPosition;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.Locale;

@Mixin(DebugEntryPosition.class)
public class DebugEntryPositionMixin {
	@Unique
	private static String towardsString(Direction direction) {
		final Direction.Axis axis = direction.getAxis();
		if (!axis.isHorizontal()) return "Invalid";
		return direction.getAxisDirection().getName() + " " + axis.getName().toUpperCase(Locale.ROOT);
	}

	@Redirect(method = "display", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;getDirection()Lnet/minecraft/core/Direction;"
	))
	Direction display_ClientFacing_direction(Entity entity) {
		return Direction4.fromYRotWRot(entity.getYRot(), MC4D.getCameraSliceWRot());
	}
	@ModifyConstant(method = "display", constant = @Constant(stringValue = "Invalid"))
	String display_Towards(String constant, @Local(name = "direction") Direction direction) {
		return towardsString(direction);
	}
	@ModifyConstant(method = "display", constant = @Constant(stringValue = "XYZ"))
	String display_XYZW(String constant) {
		return "XYZW";
	}
	@Inject(method = "lambda$display$0", at = @At("TAIL"))
	private static void display_XYZ(Minecraft minecraft, DebugFact fact, CallbackInfo ci) {
		//noinspection DataFlowIssue
		fact.text(" / ").formattedValue("%.3f", ((Entity4) minecraft.getCameraEntity()).getW());
	}
	@Inject(method = "lambda$display$1", at = @At("TAIL"))
	private static void display_Block(BlockPos feetPos, DebugFact fact, CallbackInfo ci) {
		fact.text(" ").value(Vec4i.getW(feetPos));
	}
	@Definition(id = "text", method = "Lnet/minecraft/client/gui/components/debug/DebugFact;text(Ljava/lang/String;)Lnet/minecraft/client/gui/components/debug/DebugFact;")
	@Expression("?.text(' [')")
	@ModifyReceiver(method = "lambda$display$2", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static DebugFact display_Chunk_w(DebugFact fact, String string, @Local(argsOnly = true, name = "chunkPos") ChunkPos chunkPos) {
		return fact.text(" ").value(ChunkPos4.as(chunkPos).w());
	}
	@Definition(id = "text", method = "Lnet/minecraft/client/gui/components/debug/DebugFact;text(Ljava/lang/String;)Lnet/minecraft/client/gui/components/debug/DebugFact;")
	@Expression("?.text(' in ')")
	@ModifyReceiver(method = "lambda$display$2", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static DebugFact display_Chunk_getRegionLocalW(DebugFact fact, String string, @Local(argsOnly = true, name = "chunkPos") ChunkPos chunkPos) {
		return fact.text(" ").value(ChunkPos4.as(chunkPos).getRegionLocalW());
	}
	@ModifyArgs(method = "lambda$display$2", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/gui/components/debug/DebugFact;formattedValue(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/client/gui/components/debug/DebugFact;"
	))
	private static void display_Chunk_mca(Args args, @Local(argsOnly = true, name = "chunkPos") ChunkPos chunkPos) {
		args.set(0, args.<String>get(0).replace(".mca", ".%d.mca"));
		args.set(1, ArrayUtils.addAll((Object[]) args.get(1), ChunkPos4.as(chunkPos).getRegionW()));
	}
	@ModifyConstant(method = "display", constant = @Constant(stringValue = "Facing"))
	String display_ClientFacing(String constant) {
		return "Client Facing";
	}
	@Definition(id = "addFactToGroup", method = "Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;addFactToGroup(Lnet/minecraft/client/gui/components/debug/DebugGroup;Ljava/lang/String;Ljava/util/function/Consumer;)V")
	@Expression("?.addFactToGroup(?, 'Facing', ?)")
	@Inject(method = "display", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
	void display_ServerFacing(DebugScreenDisplayer displayer, Level serverOrClientLevel, LevelChunk clientChunk, LevelChunk serverChunk, CallbackInfo ci, @Local(name = "entity") Entity entity) {
		final Entity4 entity4 = (Entity4) entity;
		final float yRot = entity.getYRot();
		final float xRot = entity.getXRot();
		final float wRot = entity4.getWRot();
		final float vRot = entity4.getVRot();
		final Direction direction = Direction4.fromYRotWRot(yRot, wRot);
		displayer.addFactToGroup(
			DebugGroups.POSITION,
			"Server Facing",
			fact -> fact.value(direction.toString())
				.text(" (")
				.value(towardsString(direction))
				.text(") (")
				.formattedValue("%.1f", Mth.wrapDegrees(yRot))
				.text(" / ")
				.formattedValue("%.1f", Mth.wrapDegrees(xRot))
				.text(" / ")
				.formattedValue("%.1f", Mth.wrapDegrees(wRot))
				.text(" / ")
				.formattedValue("%.1f", Mth.wrapDegrees(vRot))
				.text(")")
		);
	}
}
