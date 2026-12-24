package com.iluha168.mc4d.mixin.net.minecraft.server.level;

import com.iluha168.mc4d.api.net.minecraft.core.Vec4i;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket4;
import com.iluha168.mc4d.api.net.minecraft.network.protocol.game.ClientboundSoundPacket4;
import com.iluha168.mc4d.api.net.minecraft.server.level.ServerLevel4;
import com.iluha168.mc4d.api.net.minecraft.server.players.PlayerList4;
import com.iluha168.mc4d.api.net.minecraft.world.entity.Entity4;
import com.iluha168.mc4d.api.net.minecraft.world.level.ChunkPos4;
import com.iluha168.mc4d.api.net.minecraft.world.level.Level4;
import com.iluha168.mc4d.api.net.minecraft.world.level.LevelReader4;
import com.iluha168.mc4d.api.net.minecraft.world.level.biome.BiomeResolver4;
import com.iluha168.mc4d.api.net.minecraft.world.level.chunk.LevelChunkSection4;
import com.iluha168.mc4d.api.net.minecraft.world.phys.Vec4;
import com.iluha168.mc4d.mixin.net.minecraft.world.level.LevelMixin;
import com.iluha168.mc4d.util.Err4;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerLevel.class)
class ServerLevelMixin extends LevelMixin implements ServerLevel4 {
	@Shadow
	public ServerChunkCache getChunkSource() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	@Final
	public static BlockPos END_SPAWN_POINT;

	@Shadow
	@Final
	private ServerChunkCache chunkSource;

	@Shadow
	@Final
	private List<ServerPlayer> players;

	@Shadow
	@Final
	private MinecraftServer server;

	@Shadow
	@Final
	private BiomeResolver uncachedBiomeResolver;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void staticFixes(CallbackInfo ci) {
		Vec4i.setW(END_SPAWN_POINT, END_SPAWN_POINT.getZ());
	}

	@Overwrite
	@Deprecated
	public Holder<Biome> getUncachedNoiseBiome(int quartX, int quartY, int quartZ) {
		throw Err4.arguments3("LevelReader4#getUncachedNoiseBiome");
	}
	@Override
	public Holder<Biome> getUncachedNoiseBiome(int quartX, int quartY, int quartZ, int quartW) {
		return ((BiomeResolver4) this.uncachedBiomeResolver).getNoiseBiome(quartX, quartY, quartZ, quartW);
	}

	@Definition(id = "minZ", local = @Local(type = int.class, name = "minZ"))
	@Definition(id = "chunkPos", local = @Local(type = ChunkPos.class, name = "chunkPos"))
	@Definition(id = "getMinBlockZ", method = "Lnet/minecraft/world/level/ChunkPos;getMinBlockZ()I")
	@Expression("minZ = @(chunkPos.getMinBlockZ())")
	@Inject(method = "tickChunk", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tickChunk_minW(LevelChunk chunk, int tickSpeed, CallbackInfo ci, @Share("minW") LocalIntRef minW, @Local(name = "chunkPos") ChunkPos chunkPos) {
		minW.set(ChunkPos4.as(chunkPos).getMinBlockW());
	}
	@Definition(id = "getBlockRandomPos", method = "Lnet/minecraft/server/level/ServerLevel;getBlockRandomPos(IIII)Lnet/minecraft/core/BlockPos;")
	@Definition(id = "minX", local = @Local(type = int.class, name = "minX"))
	@Definition(id = "minZ", local = @Local(type = int.class, name = "minZ"))
	@Expression("?.getBlockRandomPos(minX, ?, minZ, ?)")
	@Redirect(method = "tickChunk", at = @At("MIXINEXTRAS:EXPRESSION"))
	BlockPos tickChunk_getBlockRandomPos(ServerLevel instance, int x, int y, int z, int yMask, @Share("minW") LocalIntRef minW) {
		return ((Level4) instance).getBlockRandomPos(x, y, z, minW.get(), yMask);
	}
	@Redirect(method = "tickChunk", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;getBlockState(III)Lnet/minecraft/world/level/block/state/BlockState;"
	))
	BlockState tickChunk_getBlockState(
		LevelChunkSection instance, int sectionX, int sectionY, int sectionZ,
		@Local(name = "pos") BlockPos pos, @Share("minW") LocalIntRef minW
	) {
		return ((LevelChunkSection4) instance).getBlockState(sectionX, sectionY, sectionZ, Vec4i.getW(pos) - minW.get());
	}

	@Definition(id = "minZ", local = @Local(type = int.class, name = "minZ"))
	@Definition(id = "chunkPos", local = @Local(type = ChunkPos.class, name = "chunkPos"))
	@Definition(id = "getMinBlockZ", method = "Lnet/minecraft/world/level/ChunkPos;getMinBlockZ()I")
	@Expression("minZ = @(chunkPos.getMinBlockZ())")
	@Inject(method = "tickThunder", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tickThunder_minW(LevelChunk chunk, CallbackInfo ci, @Share("minW") LocalIntRef minW, @Local(name = "chunkPos") ChunkPos chunkPos) {
		minW.set(ChunkPos4.as(chunkPos).getMinBlockW());
	}
	@Definition(id = "getBlockRandomPos", method = "Lnet/minecraft/server/level/ServerLevel;getBlockRandomPos(IIII)Lnet/minecraft/core/BlockPos;")
	@Definition(id = "minX", local = @Local(type = int.class, name = "minX"))
	@Definition(id = "minZ", local = @Local(type = int.class, name = "minZ"))
	@Expression("?.getBlockRandomPos(minX, ?, minZ, ?)")
	@Redirect(method = "tickThunder", at = @At("MIXINEXTRAS:EXPRESSION"))
	BlockPos tickThunder_getBlockRandomPos(ServerLevel instance, int x, int y, int z, int yMask, @Share("minW") LocalIntRef minW) {
		return ((Level4) instance).getBlockRandomPos(x, y, z, minW.get(), yMask);
	}
	@Definition(id = "horse", local = @Local(type = SkeletonHorse.class, name = "horse"))
	@Definition(id = "setPos", method = "Lnet/minecraft/world/entity/animal/equine/SkeletonHorse;setPos(DDD)V")
	@Expression("horse.setPos(?, ?, ?)")
	@Redirect(method = "tickThunder", at = @At("MIXINEXTRAS:EXPRESSION"))
	void tickThunder_moveHorse(SkeletonHorse instance, double x, double y, double z, @Local(name = "pos") BlockPos pos) {
		instance.setPos(new Vec4(x, y, z, Vec4i.getW(pos)));
	}

	@Redirect(method = "lambda$findLightningRod$1", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerLevel;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"
	))
	int findLightningRod(ServerLevel instance, Heightmap.Types types, int x, int z, @Local(argsOnly = true, name = "lightningRodPos") BlockPos lightningRodPos) {
		return ((LevelReader4) instance).getHeight(types, x, z, Vec4i.getW(lightningRodPos));
	}

	@Redirect(method = "getCurrentDifficultyAt", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/level/ServerLevel;getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"
	))
	ChunkAccess getCurrentDifficultyAt(ServerLevel instance, int x, int z, ChunkStatus chunkStatus, boolean loadOrGenerate, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		return ((LevelReader4) instance).getChunk(x, z, SectionPos.blockToSectionCoord(Vec4i.getW(pos)), chunkStatus, loadOrGenerate);
	}

	@Definition(id = "zd", local = @Local(type = double.class, name = "zd"))
	@Expression("zd * zd")
	@ModifyExpressionValue(method = "destroyBlockProgress", at = @At("MIXINEXTRAS:EXPRESSION"))
	double destroyBlockProgress(double original, @Local(argsOnly = true, name = "blockPos") BlockPos blockPos, @Local(name = "player") ServerPlayer player) {
		final double wd = Vec4i.getW(blockPos) - ((Entity4) player).getW();
		return original + wd * wd;
	}

	@Overwrite
	@Deprecated
	public void playSeededSound(@Nullable Entity except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed) {
		throw Err4.arguments3("Level4#playSeededSound");
	}
	@Override
	public void playSeededSound(
		@Nullable Entity except, double x, double y, double z, double w, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed
	) {
		// TODO net.neoforged.neoforge.event.EventHooks.onPlaySoundAtPosition
		((PlayerList4) this.server.getPlayerList())
			.broadcast(
				except instanceof Player player ? player : null,
				x, y, z, w,
				sound.value().getRange(volume),
				this.dimension(),
				ClientboundSoundPacket4.from(sound, source, x, y, z, w, volume, pitch, seed)
			);
	}

	@Redirect(method = "playSeededSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/players/PlayerList;broadcast(Lnet/minecraft/world/entity/player/Player;DDDDLnet/minecraft/resources/ResourceKey;Lnet/minecraft/network/protocol/Packet;)V"
	))
	void playSeededSound(
		PlayerList instance, @Nullable Player except, double x, double y, double z, double range, ResourceKey<Level> dimension, Packet<?> packet,
		@Local(argsOnly = true, name = "sourceEntity") Entity sourceEntity
	) {
		((PlayerList4) instance).broadcast(except, x, y, z, ((Entity4) sourceEntity).getW(), range, dimension, packet);
	}

	@Redirect(method = "levelEvent", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/players/PlayerList;broadcast(Lnet/minecraft/world/entity/player/Player;DDDDLnet/minecraft/resources/ResourceKey;Lnet/minecraft/network/protocol/Packet;)V"
	))
	void levelEvent(PlayerList instance, @Nullable Player except, double x, double y, double z, double range, ResourceKey<Level> dimension, Packet<?> packet, @Local(argsOnly = true, name = "pos") BlockPos pos) {
		((PlayerList4) instance).broadcast(except, x, y, z, Vec4i.getW(pos), range, dimension, packet);
	}

	// TODO explode

	@Redirect(method = "runBlockEvents", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/server/players/PlayerList;broadcast(Lnet/minecraft/world/entity/player/Player;DDDDLnet/minecraft/resources/ResourceKey;Lnet/minecraft/network/protocol/Packet;)V"
	))
	void runBlockEvents(PlayerList instance, @Nullable Player except, double x, double y, double z, double range, ResourceKey<Level> dimension, Packet<?> packet, @Local(name = "eventData") BlockEventData eventData) {
		((PlayerList4) instance).broadcast(except, x, y, z, Vec4i.getW(eventData.pos()), range, dimension, packet);
	}

	@Overwrite
	@Deprecated
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double speed
	) {
		throw Err4.arguments3("ServerLevel4#sendParticles");
	}
	@Override
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed
	) {
		return this.sendParticles(
			particle, false, false, x, y, z, w, count, xDist, yDist, zDist, wDist,
			speed, speed, speed, speed, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT
		);
	}

	@Overwrite
	@Deprecated
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double speed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		throw Err4.arguments3("ServerLevel4#sendParticles");
	}
	@Override
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		return this.sendParticles(
			particle, false, false, x, y, z, w, count, xDist, yDist, zDist, wDist,
			speed, speed, speed, speed, randomizationType
		);
	}

	@Overwrite
	@Deprecated
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double xSpeed, double ySpeed, double zSpeed
	) {
		throw Err4.arguments3("ServerLevel4#sendParticles");
	}
	@Override
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double xSpeed, double ySpeed, double zSpeed, double wSpeed
	) {
		return this.sendParticles(
			particle, false, false, x, y, z, w, count, xDist, yDist, zDist, wDist,
			xSpeed, ySpeed, zSpeed, wSpeed, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT
		);
	}

	@Overwrite
	@Deprecated
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double xSpeed, double ySpeed, double zSpeed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		throw Err4.arguments3("ServerLevel4#sendParticles");
	}
	@Override
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double xSpeed, double ySpeed, double zSpeed, double wSpeed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		return this.sendParticles(
			particle, false, false, x, y, z, w, count, xDist, yDist, zDist, wDist,
			xSpeed, ySpeed, zSpeed, wSpeed, randomizationType
		);
	}

	@Overwrite
	@Deprecated
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double speed
	) {
		throw Err4.arguments3("ServerLevel4#sendParticles");
	}
	@Override
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed
	) {
		return this.sendParticles(
			particle, overrideLimiter, alwaysShow, x, y, z, w, count, xDist, yDist, zDist, wDist,
			speed, speed, speed, speed, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT
		);
	}

	@Overwrite
	@Deprecated
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double speed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		throw Err4.arguments3("ServerLevel4#sendParticles");
	}
	@Override
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		return this.sendParticles(
			particle, overrideLimiter, alwaysShow, x, y, z, w, count, xDist, yDist, zDist, wDist,
			speed, speed, speed, speed, randomizationType
		);
	}

	@Overwrite
	@Deprecated
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double xSpeed, double ySpeed, double zSpeed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		throw Err4.arguments3("ServerLevel4#sendParticles");
	}
	@Override
	public <T extends ParticleOptions> int sendParticles(
		T particle,
		boolean overrideLimiter, boolean alwaysShow,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double xSpeed, double ySpeed, double zSpeed, double wSpeed,
		ClientboundLevelParticlesPacket.RandomizationType randomizationType
	) {
		final ClientboundLevelParticlesPacket packet = ClientboundLevelParticlesPacket4.from(
			particle, overrideLimiter, alwaysShow, x, y, z, w,
			(float) xDist, (float) yDist, (float) zDist, (float) wDist,
			(float) xSpeed, (float) ySpeed, (float) zSpeed, (float) wSpeed,
			count, randomizationType
		);
		int result = 0;

		for (ServerPlayer player : this.players) {
			if (this.sendParticles(player, overrideLimiter, x, y, z, w, packet)) {
				result++;
			}
		}

		return result;
	}

	@Overwrite
	@Deprecated
	public <T extends ParticleOptions> boolean sendParticles(
		ServerPlayer player,
		T particle,
		boolean overrideLimiter,
		boolean alwaysShow,
		double x, double y, double z,
		int count,
		double xDist, double yDist, double zDist,
		double speed
	) {
		throw Err4.arguments3("ServerLevel4#sendParticles");
	}
	@Override
	public <T extends ParticleOptions> boolean sendParticles(
		ServerPlayer player,
		T particle,
		boolean overrideLimiter,
		boolean alwaysShow,
		double x, double y, double z, double w,
		int count,
		double xDist, double yDist, double zDist, double wDist,
		double speed
	) {
		Packet<?> packet = ClientboundLevelParticlesPacket4.from(
			particle, overrideLimiter, alwaysShow, x, y, z, w, (float)xDist, (float)yDist, (float)zDist, (float)wDist, (float)speed, count
		);
		return this.sendParticles(player, overrideLimiter, x, y, z, w, packet);
	}

	@Overwrite
	@Deprecated
	private boolean sendParticles(ServerPlayer player, boolean overrideLimiter, double x, double y, double z, Packet<?> packet) {
		throw Err4.arguments3(null);
	}
	@Unique
	private boolean sendParticles(ServerPlayer player, boolean overrideLimiter, double x, double y, double z, double w, Packet<?> packet) {
		//noinspection resource
		if (player.level() != (Object) this) {
			return false;
		}
		BlockPos pos = player.blockPosition();
		if (pos.closerToCenterThan(new Vec4(x, y, z, w), overrideLimiter ? 512.0 : 32.0)) {
			player.connection.send(packet);
			return true;
		} else {
			return false;
		}
	}

	@Overwrite
	@Deprecated
	public boolean setChunkForced(int chunkX, int chunkZ, boolean forced) {
		throw Err4.arguments2("ServerLevel4#setChunkForced");
	}
	@Override
	public boolean setChunkForced(int chunkX, int chunkZ, int chunkW, boolean forced) {
		boolean updated = this.chunkSource.updateChunkForced(ChunkPos4.from(chunkX, chunkZ, chunkW), forced);
		if (forced && updated) {
			this.getChunk(chunkX, chunkZ, chunkW);
		}
		return updated;
	}

	// TODO dumpEntities
	// TODO dumpBlockEntityTickers
}
