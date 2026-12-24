package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import net.minecraft.network.protocol.game.VecDeltaCodec;

/**
 * Implemented by {@link VecDeltaCodec}.
 */
public interface VecDeltaCodec4 {
	static boolean isDeltaTooBig(long xa, long ya, long za, long wa) {
		return xa < Short.MIN_VALUE || xa > Short.MAX_VALUE
			|| ya < Short.MIN_VALUE || ya > Short.MAX_VALUE
			|| za < Short.MIN_VALUE || za > Short.MAX_VALUE
			|| wa < Short.MIN_VALUE || wa > Short.MAX_VALUE;
	}

	Vec4 decode(long xa, long ya, long za, long wa);

	long encodeW(Vec4 pos);
}
