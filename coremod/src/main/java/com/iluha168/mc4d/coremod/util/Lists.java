package com.iluha168.mc4d.coremod.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;

public interface Lists {
	@SafeVarargs
	static <T> ImmutableList<T> concat(ImmutableList<? extends T>... lists) {
		return ImmutableList.copyOf(Iterables.concat(lists));
	}
}
