package com.iluha168.mc4d.mixin.net.neoforged.neoforge.common.util;

import net.neoforged.neoforge.common.util.FakePlayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FakePlayer.class)
class FakePlayerMixin {
	// TODO everything

	@Mixin(targets = "net.neoforged.neoforge.common.util.FakePlayer$FakePlayerNetHandler")
	static class FakePlayerNetHandlerMixin {
		// TODO teleport
		// TODO everything else
	}
}
