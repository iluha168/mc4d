package com.iluha168.mc4d.mixin.net.minecraft.core;

import com.iluha168.mc4d.api.net.minecraft.core.PositionAndRotation4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Objects;

@Mixin(PositionAndRotation.class)
public interface PositionAndRotationMixin extends PositionAndRotation4 {
	@Shadow
	Vec3 position();

	@Shadow
	float yRot();

	@Shadow
	float xRot();

	@Definition(id = "STREAM_CODEC", field = "Lnet/minecraft/core/PositionAndRotation;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;")
	@Expression("STREAM_CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static StreamCodec<ByteBuf, PositionAndRotation> STREAM_CODEC(StreamCodec<ByteBuf, PositionAndRotation> original) {
		return StreamCodec.composite(
			Vec4.STREAM_CODEC, value -> (Vec4) value.position(),
			ByteBufCodecs.FLOAT, PositionAndRotation::yRot,
			ByteBufCodecs.FLOAT, PositionAndRotation::xRot,
			ByteBufCodecs.FLOAT, value -> ((PositionAndRotation4) value).wRot(),
			ByteBufCodecs.FLOAT, value -> ((PositionAndRotation4) value).vRot(),
			PositionAndRotation4::of
		);
	}

	@Overwrite
	@Deprecated
	default boolean is(Vec3 position, float yRot, float xRot) {
		throw Err4.rotation("PositionAndRotation4#is");
	}
	@Override
	default boolean is(Vec3 position, float yRot, float xRot, float wRot, float vRot) {
		return this.yRot() == yRot && this.xRot() == xRot && this.wRot() == wRot && this.vRot() == vRot && Objects.equals(this.position(), position);
	}

	@Overwrite
	@Deprecated
	static PositionAndRotation of(Vec3 position, float yRot, float xRot) {
		throw Err4.rotation("PositionAndRotation4#of");
	}

	@Mixin(PositionAndRotation.Immutable.class)
	abstract class ImmutableMixin implements PositionAndRotation4.Immutable {
		@Unique private float wRot = Float.NaN;
		@Unique private float vRot = Float.NaN;

		@Override
		public float wRot() {
			if (Float.isNaN(this.wRot)) throw Err4.field4missing("wRot");
			return this.wRot;
		}
		@Override
		public void setWRot(float wRot) {
			this.wRot = wRot;
		}

		@Override
		public float vRot() {
			if (Float.isNaN(this.vRot)) throw Err4.field4missing("vRot");
			return this.vRot;
		}
		@Override
		public void setVRot(float vRot) {
			this.vRot = vRot;
		}

		@WrapMethod(method = "equals")
		public boolean equals(Object o, Operation<Boolean> original) {
			if (!original.call(o)) {
				return false;
			}
			final PositionAndRotation4 o4 = (PositionAndRotation4) o;
			return this.wRot == o4.wRot() && this.vRot == o4.vRot();
		}

		@WrapMethod(method = "hashCode")
		public int hashCode(Operation<Integer> original) {
			return (original.call() * 31 + Float.hashCode(this.wRot)) * 31 + Float.hashCode(this.vRot);
		}
	}

	@Mixin(PositionAndRotation.Mutable.class)
	abstract class MutableMixin implements PositionAndRotation4.Mutable {
		@Shadow private Vec3 position;
		@Shadow private float yRot;
		@Shadow private float xRot;

		@Shadow
		public abstract float yRot();

		@Shadow
		public abstract float xRot();

		@Unique private float wRot;
		@Unique private float vRot;

		@Override
		public float wRot() {
			return this.wRot;
		}

		@Override
		public float vRot() {
			return this.vRot;
		}

		@Redirect(method = "immutable", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/PositionAndRotation;of(Lnet/minecraft/world/phys/Vec3;FF)Lnet/minecraft/core/PositionAndRotation;"
		))
		PositionAndRotation immutable(Vec3 position, float yRot, float xRot) {
			return PositionAndRotation4.of(position, yRot, xRot, this.wRot, this.vRot);
		}

		@Overwrite
		@Deprecated
		public void set(Vec3 position, float yRot, float xRot) {
			throw Err4.rotation("PositionAndRotation4.Mutable#set");
		}
		@Override
		public void set(Vec3 position, float yRot, float xRot, float wRot, float vRot) {
			this.position = position;
			this.yRot = yRot;
			this.xRot = xRot;
			this.wRot = wRot;
			this.vRot = vRot;
		}

		@Overwrite
		@Deprecated
		public void addRotation(float yRot, float xRot) {
			throw Err4.rotation("PositionAndRotation4.Mutable#addRotation");
		}
		@Override
		public void addRotation(float yRot, float xRot, float wRot, float vRot) {
			this.yRot += yRot;
			this.xRot += xRot;
			this.wRot += wRot;
			this.vRot += vRot;
		}
	}
}
