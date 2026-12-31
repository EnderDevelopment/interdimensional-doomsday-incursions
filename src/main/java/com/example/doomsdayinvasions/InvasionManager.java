package com.example.doomsdayinvasions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Runs periodic "incursions": a hostile strike force from another dimension
 * breaks into the Overworld near a random player. Incursions can be stopped
 * by a Nether Star Bomb blast or a Beacon Laser burst; when an incursion
 * rally point is hit by one of those, the whole strike force is repelled.
 */
public final class InvasionManager {
    private static final int INVASION_INTERVAL_TICKS = 20 * 60 * 10; // every 10 minutes
    private static final int STRIKE_FORCE_SIZE = 12;
    private static final int REPEL_RADIUS = 48;

    // active rally points: key = incursion id, value = rally pos
    private static final Map<UUID, BlockPos> ACTIVE_INCURSIONS = new HashMap<>();
    private static int ticksUntilNextInvasion = INVASION_INTERVAL_TICKS / 4;

    private InvasionManager() {
    }

    public static void init() {
        // registered by the server tick entry
    }

    public static void serverTick(MinecraftServer server) {
        if (--ticksUntilNextInvasion > 0) {
            return;
        }
        ticksUntilNextInvasion = INVASION_INTERVAL_TICKS;
        ServerLevel overworld = server.overworld();
        List<ServerPlayer> players = overworld.players();
        if (players.isEmpty()) {
            return;
        }
        ServerPlayer target = players.get(overworld.random.nextInt(players.size()));
        startIncursion(server, overworld, target);
    }

    public static void startIncursion(MinecraftServer server, ServerLevel overworld, ServerPlayer target) {
        RandomSource random = overworld.random;
        // pick the attacking "planet": nether or end
        ServerLevel home = random.nextBoolean() ? server.getLevel(Level.NETHER) : server.getLevel(Level.END);
        if (home == null) {
            home = overworld;
        }
        String homeName = home.dimension().identifier().getPath();

        BlockPos rally = target.blockPosition().offset(
                random.nextInt(41) - 20, 0, random.nextInt(41) - 20);
        rally = new BlockPos(rally.getX(), overworld.getHeight(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, rally.getX(), rally.getZ()),
                rally.getZ());

        int spawned = 0;
        for (int i = 0; i < STRIKE_FORCE_SIZE; i++) {
            Mob mob = spawnInvader(overworld, rally, random, homeName);
            if (mob != null) {
                spawned++;
            }
        }
        if (spawned == 0) {
            return;
        }
        ACTIVE_INCURSIONS.put(UUID.randomUUID(), rally.immutable());
        broadcast(server, Component.literal(
                "DOOMSDAY INCURSION! A strike force of " + spawned + " raiders from the "
                        + homeName + " has breached the Overworld near "
                        + target.getName().getString() + "!"));
        rallyBreakEffect(overworld, rally);
    }

    private static Mob spawnInvader(ServerLevel level, BlockPos rally, RandomSource random, String homeName) {
        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos pos = rally.offset(random.nextInt(15) - 7, 2, random.nextInt(15) - 7);
            EntityType<? extends Monster> type = pickInvader(random, homeName);
            Monster mob = type.create(level, EntitySpawnReason.EVENT);
            if (mob != null) {
                mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
                mob.setPersistenceRequired();
                if (level.addFreshEntity(mob)) {
                    return mob;
                }
            }
        }
        return null;
    }

    private static EntityType<? extends Monster> pickInvader(RandomSource random, String homeName) {
        if (homeName.equals("the_nether")) {
            return random.nextBoolean()
                    ? EntityType.WITHER_SKELETON
                    : EntityType.BLAZE;
        }
        if (homeName.equals("the_end")) {
            return random.nextBoolean()
                    ? EntityType.ENDERMAN
                    : EntityType.PHANTOM;
        }
        return EntityType.ZOMBIE;
    }

    /**
     * Called by the Nether Star Bomb and the Beacon Laser. If the strike
     * position is close to an active rally point, the whole incursion is
     * repelled; hostile raiders in range are removed with an effect.
     */
    public static void onCounterstrike(ServerLevel level, BlockPos pos, String weaponName) {
        UUID hitIncursion = null;
        for (Map.Entry<UUID, BlockPos> entry : ACTIVE_INCURSIONS.entrySet()) {
            if (entry.getValue().distSqr(pos) <= (long) REPEL_RADIUS * REPEL_RADIUS) {
                hitIncursion = entry.getKey();
                break;
            }
        }
        if (hitIncursion != null) {
            ACTIVE_INCURSIONS.remove(hitIncursion);
            int repelled = repelRaiders(level, pos);
            broadcast(level.getServer(), Component.literal(
                    "The incursion was stopped by " + weaponName + "! " + repelled
                            + " raiders were repelled back to their home dimension."));
            portalBurstEffect(level, pos);
        }
    }

    private static int repelRaiders(ServerLevel level, BlockPos center) {
        int count = 0;
        for (Monster mob : level.getEntitiesOfClass(Monster.class,
                new net.minecraft.world.phys.AABB(center).inflate(REPEL_RADIUS),
                m -> m.isPersistenceRequired())) {
            count++;
            level.sendParticles(ParticleTypes.PORTAL,
                    mob.getX(), mob.getY() + 1.0, mob.getZ(), 20, 0.5, 1.0, 0.5, 0.2);
            mob.discard();
        }
        return count;
    }

    private static void broadcast(MinecraftServer server, Component message) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
        }
    }

    private static void rallyBreakEffect(ServerLevel level, BlockPos pos) {
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
        level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    private static void portalBurstEffect(ServerLevel level, BlockPos pos) {
        level.sendParticles(ParticleTypes.PORTAL,
                pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 80, 3.0, 2.0, 3.0, 0.5);
        level.playSound(null, pos, SoundEvents.END_PORTAL, SoundSource.HOSTILE, 2.0F, 1.4F);
    }

    public static boolean hasActiveIncursions() {
        return !ACTIVE_INCURSIONS.isEmpty();
    }
}
