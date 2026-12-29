package com.iluha168.mc4d.api.net.minecraft.network.protocol.game;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by {@link ClientboundSoundPacket}.
 */
public interface ClientboundSoundPacket4 {
	static ClientboundSoundPacket from(
		Holder<SoundEvent> sound, SoundSource source,
		double x, double y, double z, double w,
		float volume, float pitch, long seed
	) {
		ClientboundSoundPacket packet = new ClientboundSoundPacket(sound, source, x, y, z, volume, pitch, seed);
		packet.setW(w);
		return packet;
	}

	default double getW() { throw Err4.unimplemented(); }
	@ApiStatus.Internal
	default void setW(double w) { throw Err4.unimplemented(); }
}
