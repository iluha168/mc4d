package com.iluha168.mc4d.api.net.minecraft.server.players;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by {@link net.minecraft.server.players.PlayerList}.
 */
public interface PlayerList4 {
	default void broadcast(@Nullable Player except, double x, double y, double z, double w, double range, ResourceKey<Level> dimension, Packet<?> packet) { throw Err4.unimplemented(); }
}
