package com.iluha168.mc4d.mixin.net.minecraft.commands.suggestions;

import com.iluha168.mc4d.api.net.minecraft.commands.suggestions.SuggestionContext4;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.suggestions.SuggestionContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

@Mixin(SuggestionContext.class)
interface SuggestionContextMixin extends SuggestionContext4 {
	@Definition(id = "fullValue", local = @Local(type = String.class, name = "fullValue"))
	@Definition(id = "coordinate", local = @Local(type = net.minecraft.commands.suggestions.SuggestionContext.TextCoordinates.class, name = "coordinate"))
	@Expression("fullValue = @(? + coordinate.?)")
	@ModifyExpressionValue(method = "suggestCoordinates", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static String suggestCoordinates_setFullValue(
		String original,
		@Local(name = "coordinate") SuggestionContext.TextCoordinates coordinate,
		@Share("fullValue3") LocalRef<String> fullValue3
	) {
		fullValue3.set(original);
		return original + " " + SuggestionContext4.TextCoordinates.as(coordinate).w();
	}

	@Definition(id = "add", method = "Ljava/util/List;add(Ljava/lang/Object;)Z")
	@Definition(id = "fullValue", local = @Local(type = String.class, name = "fullValue"))
	@Expression("?.add(fullValue)")
	@Inject(method = "suggestCoordinates", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static void suggestCoordinates_useFullValue3(
		String currentInput, Collection<SuggestionContext.TextCoordinates> allSuggestions, SuggestionsBuilder builder, Predicate<String> validator, CallbackInfoReturnable<CompletableFuture<Suggestions>> cir,
		@Local(name = "result") List<String> result,
		@Share("fullValue3") LocalRef<String> fullValue3
	) {
		result.add(fullValue3.get());
	}

	@Definition(id = "fields", local = @Local(type = String[].class, name = "fields"))
	@Expression("fields.length")
	@Inject(method = "suggestCoordinates", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 0))
	private static void suggestCoordinates_length3(
		String currentInput, Collection<SuggestionContext.TextCoordinates> allSuggestions, SuggestionsBuilder builder, Predicate<String> validator, CallbackInfoReturnable<CompletableFuture<Suggestions>> cir,
		@Local(name = "result") List<String> result,
		@Local(name = "fields") String[] fields
	) {
		if (fields.length == 3) {
			for (SuggestionContext.TextCoordinates coordinatexxx : allSuggestions) {
				String fullValue = fields[0] + " " + fields[1] + " " + fields[2] + " " + SuggestionContext4.TextCoordinates.as(coordinatexxx).w();
				if (validator.test(fullValue)) {
					result.add(fullValue);
				}
			}
		}
	}

	// more like suggestXZWCoordinates am I right
	@Definition(id = "fullValue", local = @Local(type = String.class, name = "fullValue"))
	@Definition(id = "coordinate", local = @Local(type = net.minecraft.commands.suggestions.SuggestionContext.TextCoordinates.class, name = "coordinate"))
	@Expression("fullValue = @(? + coordinate.?)")
	@ModifyExpressionValue(method = "suggestXZCoordinates", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static String suggestXZCoordinates_setFullValue(
		String original,
		@Local(name = "coordinate") SuggestionContext.TextCoordinates coordinate,
		@Share("fullValue2") LocalRef<String> fullValue2
	) {
		fullValue2.set(original);
		return original + " " + SuggestionContext4.TextCoordinates.as(coordinate).w();
	}
	@Definition(id = "add", method = "Ljava/util/List;add(Ljava/lang/Object;)Z")
	@Definition(id = "fullValue", local = @Local(type = String.class, name = "fullValue"))
	@Expression("?.add(fullValue)")
	@Inject(method = "suggestXZCoordinates", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static void suggestXZCoordinates_useFullValue2(
		String currentInput, Collection<SuggestionContext.TextCoordinates> allSuggestions, SuggestionsBuilder builder, Predicate<String> validator, CallbackInfoReturnable<CompletableFuture<Suggestions>> cir,
		@Local(name = "result") List<String> result,
		@Share("fullValue2") LocalRef<String> fullValue2
	) {
		result.add(fullValue2.get());
	}
	@Definition(id = "fields", local = @Local(type = String[].class, name = "fields"))
	@Expression("fields.length")
	@Inject(method = "suggestXZCoordinates", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static void suggestXZCoordinates_length2(
		String currentInput, Collection<SuggestionContext.TextCoordinates> allSuggestions, SuggestionsBuilder builder, Predicate<String> validator, CallbackInfoReturnable<CompletableFuture<Suggestions>> cir,
		@Local(name = "result") List<String> result,
		@Local(name = "fields") String[] fields
	) {
		if (fields.length == 2) {
			for (final SuggestionContext.TextCoordinates coordinate : allSuggestions) {
				final String fullValue2 = fields[0] + " " + fields[1] + " " + SuggestionContext4.TextCoordinates.as(coordinate).w();
				if (validator.test(fullValue2)) {
					result.add(fullValue2);
				}
			}
		}
	}

	@Mixin(SuggestionContext.TextCoordinates.class)
	class TextCoordinatesMixin implements SuggestionContext4.TextCoordinates {
		@Shadow
		@Final
		public static SuggestionContext.TextCoordinates DEFAULT_LOCAL;
		@Shadow
		@Final
		public static SuggestionContext.TextCoordinates DEFAULT_GLOBAL;
		@Unique String w;

		@Override
		public String w() {
			if (this.w == null) {
				throw Err4.field4missing("w");
			}
			return this.w;
		}

		@Override
		public void setW(String w) {
			this.w = w;
		}

		@Inject(method = "<clinit>", at = @At("TAIL"))
		private static void classInit(CallbackInfo ci) {
			SuggestionContext4.TextCoordinates.as(DEFAULT_LOCAL).setW(DEFAULT_LOCAL.z());
			SuggestionContext4.TextCoordinates.as(DEFAULT_GLOBAL).setW(DEFAULT_GLOBAL.z());
		}
	}
}
