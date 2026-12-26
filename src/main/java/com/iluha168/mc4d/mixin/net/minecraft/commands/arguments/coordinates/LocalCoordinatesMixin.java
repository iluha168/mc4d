package com.iluha168.mc4d.mixin.net.minecraft.commands.arguments.coordinates;

import com.iluha168.mc4d.api.net.minecraft.commands.arguments.coordinates.LocalCoordinates4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.RotationVec;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.coordinates.LocalCoordinates;
import net.minecraft.commands.arguments.coordinates.WorldCoordinates;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalCoordinates.class)
interface LocalCoordinatesMixin extends LocalCoordinates4 {
	@Shadow
	private static double readDouble(StringReader reader, int start) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Redirect(method = "getRotation", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/phys/Vec2;ZERO:Lnet/minecraft/world/phys/Vec2;",
		opcode = Opcodes.GETSTATIC
	))
	private Vec2 getRotation() {
		return RotationVec.ZERO;
	}

	@ModifyExpressionValue(method = "parseXYZ", at = @At(
		value = "NEW",
		target = "(DDD)Lnet/minecraft/commands/arguments/coordinates/LocalCoordinates$XYZ;"
	))
	private static LocalCoordinates.XYZ parseXYZ(
		LocalCoordinates.XYZ parsed,
		@Local(argsOnly = true, name = "reader") StringReader reader,
		@Local(name = "start") int start
	) throws CommandSyntaxException {
		if (reader.canRead() && reader.peek() == ' ') {
			reader.skip();
			LocalCoordinates4.XYZ.as(parsed).setAnth(readDouble(reader, start));
			return parsed;
		} else {
			reader.setCursor(start);
			throw WorldCoordinates.ERROR_NOT_COMPLETE_3D.createWithContext(reader);
		}
	}

	@ModifyExpressionValue(method = "parseXZ", at = @At(
		value = "NEW",
		target = "(DD)Lnet/minecraft/commands/arguments/coordinates/LocalCoordinates$XZ;"
	))
	private static LocalCoordinates.XZ parseXZ(
		LocalCoordinates.XZ parsed,
		@Local(argsOnly = true, name = "reader") StringReader reader,
		@Local(name = "start") int start
	) throws CommandSyntaxException {
		if (reader.canRead() && reader.peek() == ' ') {
			reader.skip();
			LocalCoordinates4.XZ.as(parsed).setAnth(readDouble(reader, start));
			return parsed;
		} else {
			reader.setCursor(start);
			throw WorldCoordinates.ERROR_NOT_COMPLETE_2D.createWithContext(reader);
		}
	}

	@Mixin(LocalCoordinates.XYZ.class)
	class XYZMixin implements LocalCoordinates4.XYZ {
		@Shadow
		@Final
		private double left, up, forwards;
		@Unique
		private double anth = Double.NaN;

		@Override
		public double anth() {
			if (Double.isNaN(this.anth))
				throw Err4.field4missing("anth");
			return this.anth;
		}
		@Override
		public void setAnth(double anth) {
			this.anth = anth;
		}

		@Overwrite // Other mods that target this SHOULD fail mixin applications, why modify math?
		public Vec3 apply(Vec3 source, Vec2 rotation) {
			return source.add(Vec4.applyLocalCoordinatesToRotation(
				(RotationVec) rotation,
				new Vec4(this.left, this.up, this.forwards, this.anth())
			));
		}
	}

	@Mixin(LocalCoordinates.XZ.class)
	class XZMixin implements LocalCoordinates4.XZ {
		@Shadow
		@Final
		private double left, forwards;
		@Unique
		private double anth = Double.NaN;

		@Override
		public double anth() {
			if (Double.isNaN(this.anth))
				throw Err4.field4missing("anth");
			return this.anth;
		}
		@Override
		public void setAnth(double anth) {
			this.anth = anth;
		}

		@Overwrite // Other mods that target this SHOULD fail mixin applications, why modify math?
		public Vec3 apply(Vec3 source, Vec2 rotation) {
			final RotationVec rotation4 = (RotationVec) rotation;
			return source.add(Vec4.applyLocalCoordinatesToRotation(
				// 0 pitch because the argument is horizontal (XZW).
				new RotationVec(0.0F, rotation4.y, rotation4.w, rotation4.v),
				new Vec4(this.left, 0.0, this.forwards, this.anth())
			));
		}
	}
}
