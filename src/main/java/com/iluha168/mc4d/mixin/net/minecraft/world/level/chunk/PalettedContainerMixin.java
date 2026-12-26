package com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.PalettedContainer4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.Strategy4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.world.level.chunk.PaletteResize;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PalettedContainer.class)
abstract
class PalettedContainerMixin<T> implements PalettedContainer4<T> {
	@Shadow
	public abstract void acquire();

	@Shadow
	protected abstract T getAndSet(int index, T value);

	@Shadow
	@Final
	private Strategy<T> strategy;

	@Shadow
	public abstract void release();

	@Shadow
	protected abstract void set(int index, T value);

	@Shadow
	protected abstract T get(int index);

	@Shadow
	private volatile PalettedContainer.Data<T> data;

	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = @(0)")
	@Inject(method = "fromInitializer", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static <T> void fromInitializer_w(
		Strategy<T> strategy, PalettedContainer.Initializer<T> initializer, CallbackInfoReturnable<PalettedContainer<T>> cir,
		@Share("w") LocalIntRef w
	) {
		w.set(0);
	}
	@Definition(id = "z", local = @Local(type = int.class, name = "z"))
	@Expression("z = z + @(1)")
	@ModifyExpressionValue(method = "fromInitializer", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static int fromInitializer_incrementW(int one, @Local(name = "size") int size, @Share("w") LocalIntRef w) {
		w.set(w.get() + 1);
		if (w.get() < size) return 0;
		w.set(0);
		return 1;
	}
	@Redirect(method = "fromInitializer", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/PalettedContainer$Initializer;get(III)Ljava/lang/Object;"
	))
	private static <T> T fromInitializer_get(PalettedContainer.Initializer<T> initializer, int x, int y, int z, @Share("w") LocalIntRef w) {
		if (!(initializer instanceof PalettedContainer4.Initializer<T> initializer4)) throw Err4.container3();
		return initializer4.get(x, y, z, w.get());
	}
	@Redirect(method = "fromInitializer", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/PalettedContainer;setUnchecked(IIILjava/lang/Object;)V"
	))
	private static <T> void fromInitializer_setUnchecked(PalettedContainer<T> result, int x, int y, int z, T value, @Share("w") LocalIntRef w) {
		//noinspection unchecked
		((PalettedContainer4<T>) result).setUnchecked(x, y, z, w.get(), value);
	}

	@Overwrite
	public T getAndSet(int x, int y, int z, T value) {
		throw Err4.arguments3("PalettedContainer4#getAndSet");
	}
	@Override
	public T getAndSet(int x, int y, int z, int w, T value) {
		this.acquire();
		try {
			return this.getAndSet(((Strategy4<?>) this.strategy).getIndex(x, y, z, w), value);
		} finally {
			this.release();
		}
	}

	@Overwrite
	public T getAndSetUnchecked(int x, int y, int z, T value) {
		throw Err4.arguments3("PalettedContainer4#getAndSetUnchecked");
	}
	@Override
	public T getAndSetUnchecked(int x, int y, int z, int w, T value) {
		return this.getAndSet(((Strategy4<?>) this.strategy).getIndex(x, y, z, w), value);
	}

	@Overwrite
	public void set(int x, int y, int z, T value) {
		throw Err4.arguments3("PalettedContainer4#set");
	}
	@Override
	public void set(int x, int y, int z, int w, T value) {
		this.acquire();
		try {
			this.set(((Strategy4<?>) this.strategy).getIndex(x, y, z, w), value);
		} finally {
			this.release();
		}
	}

	@Overwrite
	@Deprecated
	public void setUnchecked(int x, int y, int z, T value) {
		throw Err4.arguments3("PalettedContainer4#setUnchecked");
	}
	@Override
	public void setUnchecked(int x, int y, int z, int w, T value) {
		this.set(((Strategy4<?>) this.strategy).getIndex(x, y, z, w), value);
	}

	@Overwrite
	@Deprecated
	public void fillUnchecked(int fromX, int fromY, int fromZ, int toX, int toY, int toZ, T value) {
		throw Err4.arguments3("PalettedContainer4#fillUnchecked");
	}
	@Override
	public void fillUnchecked(int fromX, int fromY, int fromZ, int fromW, int toX, int toY, int toZ, int toW, T value) {
		@SuppressWarnings("unchecked")
		final int id = this.data.palette().idFor(value, (PaletteResize<T>) this);
		final Strategy4<?> strategy4 = (Strategy4<?>) this.strategy;
		for (int w = fromW; w <= toW; w++)
			for (int y = fromY; y <= toY; y++)
				for (int z = fromZ; z <= toZ; z++)
					for (int x = fromX; x <= toX; x++)
						this.data.storage().set(strategy4.getIndex(x, y, z, w), id);
	}

	@Overwrite
	public T get(int x, int y, int z) {
		throw Err4.arguments3("PalettedContainer4#get");
	}
	@Override
	public T get(int x, int y, int z, int w) {
		return this.get(((Strategy4<?>) this.strategy).getIndex(x, y, z, w));
	}
}
