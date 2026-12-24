package com.iluha168.mc4d.mixin.net.minecraft.world.level.chunk;

import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.LevelChunkSection4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.PalettedContainer4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.material.FluidState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunkSection.class)
class LevelChunkSectionMixin implements LevelChunkSection4 {
	@Shadow
	@Final
	private PalettedContainer<BlockState> states;

	@Shadow
	private PalettedContainerRO<Holder<Biome>> biomes;

	// In 4D a `short` is not enough to count all blocks in a section.
	@Unique private int nonEmptyBlockCount4, fluidCount4, tickingBlockCount4, tickingFluidCount4;

	@Inject(method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunkSection;)V", at = @At("TAIL"))
	void init_copy(LevelChunkSection source, CallbackInfo ci) {
		final LevelChunkSectionMixin source4 = (LevelChunkSectionMixin) (Object) source;
		//noinspection DataFlowIssue
		this.nonEmptyBlockCount4 = source4.nonEmptyBlockCount4;
		this.fluidCount4 = source4.fluidCount4;
		this.tickingBlockCount4 = source4.tickingBlockCount4;
		this.tickingFluidCount4 = source4.tickingFluidCount4;
	}

	@Overwrite
	public BlockState getBlockState(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3("LevelChunkSection4#getBlockState");
	}
	@Override
	public BlockState getBlockState(int sectionX, int sectionY, int sectionZ, int sectionW) {
		//noinspection unchecked
		return ((PalettedContainer4<BlockState>) this.states).get(sectionX, sectionY, sectionZ, sectionW);
	}

	@Overwrite
	public FluidState getFluidState(int sectionX, int sectionY, int sectionZ) {
		throw Err4.arguments3("LevelChunkSection4#getFluidState");
	}
	@Override
	public FluidState getFluidState(int sectionX, int sectionY, int sectionZ, int sectionW) {
		//noinspection unchecked
		return ((PalettedContainer4<BlockState>) this.states).get(sectionX, sectionY, sectionZ, sectionW).getFluidState();
	}

	@Overwrite
	public BlockState setBlockState(int sectionX, int sectionY, int sectionZ, BlockState state) {
		throw Err4.arguments3("LevelChunkSection4#setBlockState");
	}

	@Overwrite
	public BlockState setBlockState(int sectionX, int sectionY, int sectionZ, BlockState state, boolean checkThreading) {
		throw Err4.arguments3("LevelChunkSection4#setBlockState");
	}
	@Override
	public BlockState setBlockState(int sectionX, int sectionY, int sectionZ, int sectionW, BlockState state, boolean checkThreading) {
		@SuppressWarnings("unchecked") BlockState previous = checkThreading
			? ((PalettedContainer4<BlockState>) this.states).getAndSet(sectionX, sectionY, sectionZ, sectionW, state)
			: ((PalettedContainer4<BlockState>) this.states).getAndSetUnchecked(sectionX, sectionY, sectionZ, sectionW, state);

		// Neo: Fix MC-232360 for modded blocks (Makes modded isAir blocks not be replaced with Blocks.AIR in all-air chunk sections)
		if (!previous.isEmpty()) {
			this.nonEmptyBlockCount4--;
			if (previous.isRandomlyTicking()) {
				this.tickingBlockCount4--;
			}

			FluidState previousFluid = previous.getFluidState();
			if (!previousFluid.isEmpty()) {
				this.fluidCount4--;
				if (previousFluid.isRandomlyTicking()) {
					this.tickingFluidCount4--;
				}
			}
		}

		// Neo: Fix MC-232360 for modded blocks (Makes modded isAir blocks not be replaced with Blocks.AIR in all-air chunk sections)
		if (!state.isEmpty()) {
			this.nonEmptyBlockCount4++;
			if (state.isRandomlyTicking()) {
				this.tickingBlockCount4++;
			}

			FluidState fluid = state.getFluidState();
			if (!fluid.isEmpty()) {
				this.fluidCount4++;
				if (fluid.isRandomlyTicking()) {
					this.tickingFluidCount4++;
				}
			}
		}

		return previous;
	}

	@Overwrite
	public boolean hasOnlyAir() {
		return this.nonEmptyBlockCount4 == 0;
	}

	@Overwrite
	public boolean hasFluid() {
		return this.fluidCount4 > 0;
	}

	@Overwrite
	public boolean isRandomlyTickingBlocks() {
		return this.tickingBlockCount4 > 0;
	}

	@Overwrite
	public boolean isRandomlyTickingFluids() {
		return this.tickingFluidCount4 > 0;
	}

	@ModifyExpressionValue(method = "recalcBlockCounts", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection$1BlockCounter;nonEmptyBlockCount:I",
		opcode = Opcodes.GETFIELD
	))
	int recalcBlockCounts_nonEmptyBlockCount(int count) {
		return this.nonEmptyBlockCount4 = count;
	}
	@ModifyExpressionValue(method = "recalcBlockCounts", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection$1BlockCounter;fluidCount:I",
		opcode = Opcodes.GETFIELD
	))
	int recalcBlockCounts_fluidCount(int count) {
		return this.fluidCount4 = count;
	}
	@ModifyExpressionValue(method = "recalcBlockCounts", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection$1BlockCounter;tickingBlockCount:I",
		opcode = Opcodes.GETFIELD
	))
	int recalcBlockCounts_tickingBlockCount(int count) {
		return this.tickingBlockCount4 = count;
	}
	@ModifyExpressionValue(method = "recalcBlockCounts", at = @At(
		value = "FIELD",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection$1BlockCounter;tickingFluidCount:I",
		opcode = Opcodes.GETFIELD
	))
	int recalcBlockCounts_tickingFluidCount(int count) {
		return this.tickingFluidCount4 = count;
	}

	@Definition(id = "nonEmptyBlockCount", field = "Lnet/minecraft/world/level/chunk/LevelChunkSection;nonEmptyBlockCount:S")
	@Definition(id = "readShort", method = "Lnet/minecraft/network/FriendlyByteBuf;readShort()S")
	@Expression("this.nonEmptyBlockCount = @(?.readShort())")
	@WrapOperation(method = "read", at = @At("MIXINEXTRAS:EXPRESSION"))
	short read_nonEmptyBlockCount(FriendlyByteBuf instance, Operation<Short> original) {
		return (short) (this.nonEmptyBlockCount4 = instance.readInt());
	}
	@Definition(id = "fluidCount", field = "Lnet/minecraft/world/level/chunk/LevelChunkSection;fluidCount:S")
	@Definition(id = "readShort", method = "Lnet/minecraft/network/FriendlyByteBuf;readShort()S")
	@Expression("this.fluidCount = @(?.readShort())")
	@WrapOperation(method = "read", at = @At("MIXINEXTRAS:EXPRESSION"))
	short read_fluidCount(FriendlyByteBuf instance, Operation<Short> original) {
		return (short) (this.fluidCount4 = instance.readInt());
	}

	@Definition(id = "nonEmptyBlockCount", field = "Lnet/minecraft/world/level/chunk/LevelChunkSection;nonEmptyBlockCount:S")
	@Definition(id = "writeShort", method = "Lnet/minecraft/network/FriendlyByteBuf;writeShort(I)Lnet/minecraft/network/FriendlyByteBuf;")
	@Expression("?.writeShort(this.nonEmptyBlockCount)")
	@WrapOperation(method = "write", at = @At("MIXINEXTRAS:EXPRESSION"))
	FriendlyByteBuf write_nonEmptyBlockCount(FriendlyByteBuf instance, int value, Operation<FriendlyByteBuf> original) {
		return instance.writeInt(this.nonEmptyBlockCount4);
	}
	@Definition(id = "fluidCount", field = "Lnet/minecraft/world/level/chunk/LevelChunkSection;fluidCount:S")
	@Definition(id = "writeShort", method = "Lnet/minecraft/network/FriendlyByteBuf;writeShort(I)Lnet/minecraft/network/FriendlyByteBuf;")
	@Expression("?.writeShort(this.fluidCount)")
	@WrapOperation(method = "write", at = @At("MIXINEXTRAS:EXPRESSION"))
	FriendlyByteBuf write_fluidCount(FriendlyByteBuf instance, int value, Operation<FriendlyByteBuf> original) {
		return instance.writeInt(this.fluidCount4);
	}

	@ModifyConstant(method = "getSerializedSize", constant = @Constant(intValue = Short.BYTES * 2))
	int getSerializedSize_counters(int original) {
		return Integer.BYTES * 2;
	}

	@Overwrite
	public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3("LevelChunkSection4#getNoiseBiome");
	}
	@Override
	public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, int quartW) {
		//noinspection unchecked
		return ((PalettedContainer4<Holder<Biome>>) this.biomes).get(quartX, quartY, quartZ, quartW);
	}

	@Overwrite
	public void fillBiomesFromNoise(BiomeResolver biomeResolver, int quartMinX, int quartMinY, int quartMinZ) {
		throw Err4.arguments3("LevelChunkSection4#fillBiomesFromNoise");
	}
	@Override
	public void fillBiomesFromNoise(BiomeResolver4 biomeResolver, int quartMinX, int quartMinY, int quartMinZ, int quartMinW) {
		PalettedContainer<Holder<Biome>> newBiomes = this.biomes.recreate();
		@SuppressWarnings("unchecked") PalettedContainer4<Holder<Biome>> newBiomes4 = (PalettedContainer4<Holder<Biome>>) newBiomes;
		final int size = 4;
		for (int x = 0; x < size; x++)
			for (int y = 0; y < size; y++)
				for (int z = 0; z < size; z++)
					for (int w = 0; w < size; w++)
						newBiomes4.getAndSetUnchecked(
							x, y, z, w,
							biomeResolver.getNoiseBiome(quartMinX + x, quartMinY + y, quartMinZ + z, quartMinW + w)
						);
		this.biomes = newBiomes;
	}
}
