package com.iluha168.mc4d.mixin.net.minecraft.world.level.levelgen.structure;

import com.google.common.base.MoreObjects;
import com.iluha168.mc4d.api.net.minecraft.world.level.levelgen.structure.BoundingBox4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.lib.apache.commons.ArrayUtils;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;
import java.util.stream.IntStream;

@Mixin(BoundingBox.class)
abstract
class BoundingBoxMixin implements BoundingBox4 {
	@Shadow
	private int maxX;

	@Shadow
	private int minX;

	@Shadow
	private int maxZ;

	@Shadow
	private int minZ;

	@Shadow
	private int minY;

	@Shadow
	private int maxY;

	@Shadow
	public abstract int maxZ();

	@Definition(id = "CODEC", field = "Lnet/minecraft/world/level/levelgen/structure/BoundingBox;CODEC:Lcom/mojang/serialization/Codec;")
	@Expression("CODEC = @(?)")
	@ModifyExpressionValue(method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static Codec<BoundingBox> CODEC(Codec<BoundingBox> original) {
		return Codec.INT_STREAM
			.comapFlatMap(
				input -> Util.fixedSize(input, 8).map(ints -> BoundingBox4.from(ints[0], ints[1], ints[2], ints[3], ints[4], ints[5], ints[6], ints[7])),
				bb -> IntStream.of(bb.minX(), bb.minY(), bb.minZ(), bb.minW(), bb.maxX(), bb.maxY(), bb.maxZ(), bb.maxW())
			)
			.stable();
	}

	@ModifyExpressionValue(method = "lambda$static$3", at = @At(
		value = "NEW",
		target = "(III)Lnet/minecraft/core/BlockPos;"
	))
	private static BlockPos STREAM_CODEC_min(BlockPos original, @Local(argsOnly = true, name = "box") BoundingBox box) {
		original.setW(box.minW());
		return original;
	}
	@ModifyExpressionValue(method = "lambda$static$4", at = @At(
		value = "NEW",
		target = "(III)Lnet/minecraft/core/BlockPos;"
	))
	private static BlockPos STREAM_CODEC_max(BlockPos original, @Local(argsOnly = true, name = "box") BoundingBox box) {
		original.setW(box.maxW());
		return original;
	}
	@ModifyExpressionValue(method = "lambda$static$5", at = @At(
		value = "NEW",
		target = "(IIIIII)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"
	))
	private static BoundingBox STREAM_CODEC_new(
		BoundingBox original,
		@Local(argsOnly = true, name = "min") BlockPos min,
		@Local(argsOnly = true, name = "max") BlockPos max
	) {
		original.setMinW(min.getW());
		original.setMaxW(max.getW());
		return original;
	}

	@Unique	private int minW;
	@Unique private int maxW;
	@Unique	private boolean minWNotSet;
	@Unique	private boolean maxWNotSet;

	@Inject(method = "<init>(Lnet/minecraft/core/BlockPos;)V", at = @At("TAIL"))
	void init_blockPos(BlockPos content, CallbackInfo ci) {
		final int w = content.getW();
		this.setMinW(w);
		this.setMaxW(w);
	}
	@Inject(method = "<init>(IIIIII)V", at = @At("TAIL"))
	void init(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, CallbackInfo ci) {
		this.minWNotSet = true;
		this.maxWNotSet = true;
	}

	@ModifyExpressionValue(method = "fromCorners", at = @At(
		value = "NEW",
		target = "(IIIIII)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"
	))
	private static BoundingBox fromCorners(BoundingBox original, @Local(argsOnly = true, name = "pos0") Vec3i pos0, @Local(argsOnly = true, name = "pos1") Vec3i pos1) {
		final int pos0w = pos0.getW();
		final int pos1w = pos1.getW();
		original.setMinW(Math.min(pos0w, pos1w));
		original.setMaxW(Math.max(pos0w, pos1w));
		return original;
	}

	@ModifyExpressionValue(method = "infinite", at = @At(
		value = "NEW",
		target = "(IIIIII)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"
	))
	private static BoundingBox infinite(BoundingBox original) {
		original.setMinW(Integer.MIN_VALUE);
		original.setMaxW(Integer.MAX_VALUE);
		return original;
	}

	@Overwrite
	@Deprecated
	public static BoundingBox orientBox(int footX, int footY, int footZ, int offX, int offY, int offZ, int width, int height, int depth, Direction direction) {
		throw Err4.arguments3("BoundingBox4#orientBox");
	}

	@ModifyExpressionValue(method = "intersectingChunks", at = @At(
		value = "NEW",
		target = "(II)Lnet/minecraft/world/level/ChunkPos;",
		ordinal = 0
	))
	ChunkPos intersectingChunks_min(ChunkPos original) {
		int minChunkW = SectionPos.blockToSectionCoord(this.minW());
		original.setW(minChunkW);
		return original;
	}
	@ModifyExpressionValue(method = "intersectingChunks", at = @At(
		value = "NEW",
		target = "(II)Lnet/minecraft/world/level/ChunkPos;",
		ordinal = 1
	))
	ChunkPos intersectingChunks_max(ChunkPos original) {
		int maxChunkW = SectionPos.blockToSectionCoord(this.maxW());
		original.setW(maxChunkW);
		return original;
	}

	@Redirect(method = "intersects(Lnet/minecraft/world/level/levelgen/structure/BoundingBox;)Z", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/structure/BoundingBox;intersects(IIIIII)Z"
	))
	boolean intersects(BoundingBox instance, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, @Local(argsOnly = true, name = "other") BoundingBox other) {
		return instance.intersects(minX, minY, minZ, other.minW(), maxX, maxY, maxZ, other.maxW());
	}

	@Overwrite
	@Deprecated
	public boolean intersects(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
		throw Err4.arguments3("BoundingBox4#intersects");
	}
	@Override
	public boolean intersects(int minX, int minY, int minZ, int minW, int maxX, int maxY, int maxZ, int maxW) {
		return this.maxX >= minX && this.minX <= maxX
			&& this.maxZ >= minZ && this.minZ <= maxZ
			&& this.maxY >= minY && this.minY <= maxY
			&& this.maxW() >= minW && this.minW() <= maxW;
	}

	@Overwrite
	@Deprecated
	public boolean intersects(int minX, int minZ, int maxX, int maxZ) {
		throw Err4.arguments2("BoundingBox4#intersects4");
	}
	@Override
	public boolean intersects4(int minX, int minZ, int minW, int maxX, int maxZ, int maxW) {
		return this.maxX >= minX && this.minX <= maxX && this.maxZ >= minZ && this.minZ <= maxZ && this.maxW() >= minW && this.minW() <= maxW;
	}

	@ModifyExpressionValue(method = "encapsulatingBoxes", at = @At(
		value = "NEW",
		target = "(IIIIII)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"
	))
	private static BoundingBox encapsulatingBoxes(BoundingBox original, @Local(name = "first") BoundingBox first) {
		original.setMinW(first.minW());
		original.setMaxW(first.maxW());
		return original;
	}

	@Inject(method = "encapsulate(Lnet/minecraft/world/level/levelgen/structure/BoundingBox;)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;", at = @At("HEAD"))
	void encapsulate(BoundingBox other, CallbackInfoReturnable<BoundingBox> cir) {
		this.setMinW(Math.min(this.minW(), other.minW()));
		this.setMaxW(Math.max(this.maxW(), other.maxW()));
	}

	@ModifyExpressionValue(method = "encapsulating", at = @At(
		value = "NEW",
		target = "(IIIIII)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"
	))
	private static BoundingBox encapsulating(BoundingBox original, @Local(argsOnly = true, name = "a") BoundingBox a, @Local(argsOnly = true, name = "b") BoundingBox b) {
		original.setMinW(Math.min(a.minW(), b.minW()));
		original.setMaxW(Math.max(a.maxW(), b.maxW()));
		return original;
	}

	@Inject(method = "encapsulate(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;", at = @At("HEAD"))
	void encapsulate(BlockPos pos, CallbackInfoReturnable<BoundingBox> cir) {
		final int w = pos.getW();
		this.setMinW(Math.min(this.minW(), w));
		this.setMaxW(Math.max(this.maxW(), w));
	}

	@Overwrite
	@Deprecated
	public BoundingBox move(int dx, int dy, int dz) {
		throw Err4.arguments3("BoundingBox4#move");
	}
	@Override
	public BoundingBox move(int dx, int dy, int dz, int dw) {
		this.minX += dx;
		this.minY += dy;
		this.minZ += dz;
		this.setMinW(this.minW() + dw);
		this.maxX += dx;
		this.maxY += dy;
		this.maxZ += dz;
		this.setMaxW(this.maxW() + dw);
		return (BoundingBox) (Object) this;
	}

	@Redirect(method = "move(Lnet/minecraft/core/Vec3i;)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/structure/BoundingBox;move(III)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"
	))
	BoundingBox move(BoundingBox instance, int dx, int dy, int dz, @Local(argsOnly = true, name = "amount") Vec3i amount) {
		return instance.move(dx, dy, dz, amount.getW());
	}

	@Overwrite
	@Deprecated
	public BoundingBox moved(int dx, int dy, int dz) {
		throw Err4.arguments3("BoundingBox4#moved");
	}
	@Override
	public BoundingBox moved(int dx, int dy, int dz, int dw) {
		return BoundingBox4.from(
			this.minX + dx, this.minY + dy, this.minZ + dz, this.minW() + dw,
			this.maxX + dx, this.maxY + dy, this.maxZ + dz, this.maxW() + dw
		);
	}

	@Redirect(method = "inflatedBy(I)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/structure/BoundingBox;inflatedBy(III)Lnet/minecraft/world/level/levelgen/structure/BoundingBox;"
	))
	BoundingBox inflatedBy(BoundingBox instance, int inflateX, int inflateY, int inflateZ) {
		return instance.inflatedBy(inflateX, inflateY, inflateZ, inflateZ);
	}

	@Overwrite
	@Deprecated
	public BoundingBox inflatedBy(int inflateX, int inflateY, int inflateZ) {
		throw Err4.arguments3("BoundingBox4#inflatedBy");
	}
	@Override
	public BoundingBox inflatedBy(int inflateX, int inflateY, int inflateZ, int inflateW) {
		return BoundingBox4.from(
			this.minX - inflateX, this.minY - inflateY, this.minZ - inflateZ, this.minW() - inflateW,
			this.maxX + inflateX, this.maxY + inflateY, this.maxZ + inflateZ, this.maxW() + inflateW
		);
	}

	@Redirect(method = "isInside(Lnet/minecraft/core/Vec3i;)Z", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/structure/BoundingBox;isInside(III)Z"
	))
	boolean isInside(BoundingBox instance, int x, int y, int z, @Local(argsOnly = true, name = "pos") Vec3i pos) {
		return instance.isInside(x, y, z, pos.getW());
	}

	@Overwrite
	@Deprecated
	public boolean isInside(int x, int y, int z) {
		throw Err4.arguments3("BoundingBox4#isInside");
	}
	@Override
	public boolean isInside(int x, int y, int z, int w) {
		return x >= this.minX && x <= this.maxX
			&& z >= this.minZ && z <= this.maxZ
			&& y >= this.minY && y <= this.maxY
			&& w >= this.minW() && w <= this.maxW();
	}

	@ModifyExpressionValue(method = "getLength", at = @At(
		value = "NEW",
		target = "(III)Lnet/minecraft/core/Vec3i;"
	))
	Vec3i getLength(Vec3i original) {
		original.setW(this.maxW() - this.minW());
		return original;
	}

	public int getWSpan() {
		return this.maxW() - this.minW() + 1;
	}

	@ModifyExpressionValue(method = "getCenter", at = @At(
		value = "NEW",
		target = "(III)Lnet/minecraft/core/BlockPos;"
	))
	BlockPos getCenter(BlockPos original) {
		original.setW(this.minW() + (this.maxW() - this.minW + 1) / 2);
		return original;
	}

	@Redirect(method = { "forAllCorners", "forAllTopCorners", "forAllBottomCorners" }, at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/core/BlockPos$MutableBlockPos;set(III)Lnet/minecraft/core/BlockPos$MutableBlockPos;"
	))
	BlockPos.MutableBlockPos forAllCorners(BlockPos.MutableBlockPos instance, int x, int y, int z) {
		return instance.set(x, y, z, this.maxW());
	}
	@Inject(method = "forAllCorners", at = @At("TAIL"))
	void forAllCorners(Consumer<BlockPos> consumer, CallbackInfo ci, @Local(name = "pos") BlockPos.MutableBlockPos pos) {
		consumer.accept(pos.set(this.maxX, this.maxY, this.maxZ, this.minW()));
		consumer.accept(pos.set(this.minX, this.maxY, this.maxZ, this.minW));
		consumer.accept(pos.set(this.maxX, this.minY, this.maxZ, this.minW));
		consumer.accept(pos.set(this.minX, this.minY, this.maxZ, this.minW));
		consumer.accept(pos.set(this.maxX, this.maxY, this.minZ, this.minW));
		consumer.accept(pos.set(this.minX, this.maxY, this.minZ, this.minW));
		consumer.accept(pos.set(this.maxX, this.minY, this.minZ, this.minW));
		consumer.accept(pos.set(this.minX, this.minY, this.minZ, this.minW));
	}

	@Inject(method = "forAllTopCorners", at = @At("TAIL"))
	void forAllTopCorners(Consumer<BlockPos> consumer, CallbackInfo ci, @Local(name = "pos") BlockPos.MutableBlockPos pos) {
		consumer.accept(pos.set(this.maxX, this.maxY, this.maxZ, this.minW));
		consumer.accept(pos.set(this.minX, this.maxY, this.maxZ, this.minW));
		consumer.accept(pos.set(this.maxX, this.maxY, this.minZ, this.minW));
		consumer.accept(pos.set(this.minX, this.maxY, this.minZ, this.minW));
	}

	@Inject(method = "forAllBottomCorners", at = @At("TAIL"))
	void forAllBottomCorners(Consumer<BlockPos> consumer, CallbackInfo ci, @Local(name = "pos") BlockPos.MutableBlockPos pos) {
		consumer.accept(pos.set(this.maxX, this.minY, this.maxZ, this.minW));
		consumer.accept(pos.set(this.minX, this.minY, this.maxZ, this.minW));
		consumer.accept(pos.set(this.maxX, this.minY, this.minZ, this.minW));
		consumer.accept(pos.set(this.minX, this.minY, this.minZ, this.minW));
	}

	@Definition(id = "add", method = "Lcom/google/common/base/MoreObjects$ToStringHelper;add(Ljava/lang/String;I)Lcom/google/common/base/MoreObjects$ToStringHelper;")
	@Definition(id = "minZ", field = "Lnet/minecraft/world/level/levelgen/structure/BoundingBox;minZ:I")
	@Expression("?.add(?, this.minZ)")
	@ModifyExpressionValue(method = "toString", at = @At("MIXINEXTRAS:EXPRESSION"))
	MoreObjects.ToStringHelper toString_minW(MoreObjects.ToStringHelper original) {
		return original.add("minW", this.minWNotSet ? "missingno" : this.minW);
	}
	@Definition(id = "add", method = "Lcom/google/common/base/MoreObjects$ToStringHelper;add(Ljava/lang/String;I)Lcom/google/common/base/MoreObjects$ToStringHelper;")
	@Definition(id = "maxZ", field = "Lnet/minecraft/world/level/levelgen/structure/BoundingBox;maxZ:I")
	@Expression("?.add(?, this.maxZ)")
	@ModifyExpressionValue(method = "toString", at = @At("MIXINEXTRAS:EXPRESSION"))
	MoreObjects.ToStringHelper toString_maxW(MoreObjects.ToStringHelper original) {
		return original.add("maxW", this.maxWNotSet ? "missingno" : this.maxW);
	}

	@Expression("? == ?")
	@ModifyExpressionValue(method = "equals", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 2))
	boolean equals(boolean original, @Local(name = "that") BoundingBox that) {
		return original
			&& this.minW() == that.minW()
			&& this.maxW() == that.maxW();
	}

	@ModifyArg(method = "hashCode", at = @At(
		value = "INVOKE",
		target = "Ljava/util/Objects;hash([Ljava/lang/Object;)I"
	))
	Object[] hashCode(Object[] values) {
		return ArrayUtils.addAll(values, this.minW(), this.maxW());
	}

	@Override
	public int minW() {
		if (this.minWNotSet) throw Err4.field4missing("minW");
		return this.minW;
	}
	@Override
	public int maxW() {
		if (this.maxWNotSet) throw Err4.field4missing("maxW");
		return this.maxW;
	}

	@Override
	public void setMinW(int minW) {
		this.minW = minW;
		this.minWNotSet = false;
	}
	@Override
	public void setMaxW(int maxW) {
		this.maxW = maxW;
		this.maxWNotSet = false;
	}
}
