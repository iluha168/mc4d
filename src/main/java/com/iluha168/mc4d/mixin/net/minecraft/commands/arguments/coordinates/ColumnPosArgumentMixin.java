package com.iluha168.mc4d.mixin.net.minecraft.commands.arguments.coordinates;

import com.iluha168.mc4d.api.net.minecraft.commands.arguments.coordinates.WorldCoordinates4;
import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.server.level.ColumnPos4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.commands.arguments.coordinates.WorldCoordinate;
import net.minecraft.commands.arguments.coordinates.WorldCoordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ColumnPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Arrays;
import java.util.List;

@Mixin(ColumnPosArgument.class)
class ColumnPosArgumentMixin {
	@Shadow
	@Final
	public static SimpleCommandExceptionType ERROR_NOT_COMPLETE;

	@Redirect(method = "<clinit>", at = @At(
		value = "INVOKE",
		target = "Ljava/util/Arrays;asList([Ljava/lang/Object;)Ljava/util/List;"
	))
	private static <T> List<String> EXAMPLES(T[] a) {
		return Arrays.asList("0 0 0", "~ ~ ~", "~1 ~-2 ~3", "^ ^ ^", "^-1 ^0 ^1");
	}

	// TODO ERROR_NOT_COMPLETE

	@ModifyExpressionValue(method = "getColumnPos", at = @At(
		value = "NEW",
		target = "(II)Lnet/minecraft/server/level/ColumnPos;"
	))
	private static ColumnPos getColumnPos(ColumnPos original, @Local(name = "pos") BlockPos pos) {
		ColumnPos4.as(original).setW(Vec4i.getW(pos));
		return original;
	}

	@ModifyExpressionValue(method = "parse(Lcom/mojang/brigadier/StringReader;)Lnet/minecraft/commands/arguments/coordinates/Coordinates;", at = @At(
		value = "NEW",
		target = "(Lnet/minecraft/commands/arguments/coordinates/WorldCoordinate;Lnet/minecraft/commands/arguments/coordinates/WorldCoordinate;Lnet/minecraft/commands/arguments/coordinates/WorldCoordinate;)Lnet/minecraft/commands/arguments/coordinates/WorldCoordinates;"
	))
	private WorldCoordinates parse(
		WorldCoordinates coordinates,
		@Local(argsOnly = true, name = "reader") StringReader reader,
		@Local(name = "start") int start
	) throws CommandSyntaxException {
		if (reader.canRead() && reader.peek() == ' ') {
			reader.skip();
			WorldCoordinates4.as(coordinates).setW(WorldCoordinate.parseInt(reader));
			return coordinates;
		} else {
			reader.setCursor(start);
			throw ERROR_NOT_COMPLETE.createWithContext(reader);
		}
	}
}
