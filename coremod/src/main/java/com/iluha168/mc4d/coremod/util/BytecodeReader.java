package com.iluha168.mc4d.coremod.util;

import net.neoforged.neoforgespi.transformation.BytecodeProvider;
import org.objectweb.asm.ClassReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Helpers for reading a {@link BytecodeProvider}.
 */
public final class BytecodeReader {
	private static final Logger LOGGER = LoggerFactory.getLogger(BytecodeReader.class);

	private BytecodeReader() {}

	private static BytecodeProvider bytecodeProvider;
	public static void link(BytecodeProvider provider) {
		bytecodeProvider = provider;
	}

	/** (bytecode class name; its base class and interfaces). */
	private static final Map<String, List<String>> CACHE_BASE_CLASS_AND_INTERFACES_OF = new ConcurrentHashMap<>();

	/** {@code instanceof} on bytecode level. */
	public static boolean instanceOf(String nameToCheck, String expectedParent) {
		// Recursion base case!
		if (nameToCheck.equals(expectedParent)) return true;

		List<String> actualParents = CACHE_BASE_CLASS_AND_INTERFACES_OF.get(nameToCheck);
		if (actualParents != null) {
			return actualParents.stream().anyMatch(actualParent -> instanceOf(actualParent, expectedParent));
		}

		try {
			final ClassReader reader = new ClassReader(bytecodeProvider.getByteCode(nameToCheck.replace('/', '.')));
			actualParents = Stream.concat(Stream.ofNullable(reader.getSuperName()), Arrays.stream(reader.getInterfaces())).toList();
		} catch (ClassNotFoundException error) {
			LOGGER.warn("Failed to read ASM of class {}", nameToCheck, error);
			actualParents = List.of(); // Class cannot be found, somehow?
		}

		// Save to cache
		CACHE_BASE_CLASS_AND_INTERFACES_OF.put(nameToCheck, actualParents);
		return actualParents.stream().anyMatch(directParent -> instanceOf(directParent, expectedParent));
	}

}
