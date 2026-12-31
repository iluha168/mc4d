package com.iluha168.mc4d.coremod.util;

import net.neoforged.neoforgespi.transformation.BytecodeProvider;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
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

	/** Reads a class by its bytecode name. */
	private static ClassReader read(String name) throws ClassNotFoundException {
		return new ClassReader(bytecodeProvider.getByteCode(name.replace('/', '.')));
	}

	/** (bytecode class name; the class itself + everyone it extends and implements). */
	private static final Map<String, List<String>> CACHE_HIERARCHY_OF = new ConcurrentHashMap<>();
	/** (bytecode class name + method name + descriptor; whether the class declares it). */
	private static final Map<String, Boolean> CACHE_DECLARES_METHOD = new ConcurrentHashMap<>();

	/**
	 * Like {@link Map#computeIfAbsent}, but does not lock the map while computing.
	 * Loading a class could load other classes, so every method in this class must be recursion-safe.
	 */
	private static <T> T computeIfAbsent(Map<String, T> cache, String key, Supplier<T> compute) {
		final T cached = cache.get(key);
		if (cached != null) return cached;
		final T computed = compute.get();
		cache.put(key, computed);
		return computed;
	}

	/** {@code instanceof} on bytecode level. */
	public static boolean instanceOf(String nameToCheck, String expectedParent) {
		return nameToCheck.equals(expectedParent) || hierarchyOf(nameToCheck).contains(expectedParent);
	}

	/** {@return the class itself, then everything it extends and implements} */
	public static List<String> hierarchyOf(String name) {
		return computeIfAbsent(CACHE_HIERARCHY_OF, name, () -> {
			try {
				final ClassReader reader = read(name);
				final Stream<String> parents = Stream.concat(Stream.ofNullable(reader.getSuperName()), Arrays.stream(reader.getInterfaces()));
				return Stream.concat(Stream.of(name), parents.flatMap(parent -> hierarchyOf(parent).stream())).distinct().toList();
			} catch (ClassNotFoundException error) {
				LOGGER.warn("Failed to read ASM of class {}", name, error);
				return List.of(name); // Class cannot be found, somehow?
			}
		});
	}

	/** {@return whether the class exists, and declares the method itself, not inherits it} */
	public static boolean declaresMethod(String owner, String name, String desc) {
		return computeIfAbsent(CACHE_DECLARES_METHOD, owner + '.' + name + desc, () -> {
			try {
				final ClassNode node = new ClassNode();
				read(owner).accept(node, ClassReader.SKIP_CODE);
				return node.methods.stream().anyMatch(method -> method.name.equals(name) && method.desc.equals(desc));
			} catch (ClassNotFoundException _) {
				return false;
			}
		});
	}
}
