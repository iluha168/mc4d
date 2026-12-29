package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.util.Err4;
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

	default Vec4 decode(long xa, long ya, long za, long wa) { throw Err4.unimplemented(); }

	default long encodeW(Vec4 pos) { throw Err4.unimplemented(); }
}
