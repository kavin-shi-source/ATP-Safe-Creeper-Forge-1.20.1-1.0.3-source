package com.kavinshi.atpsafecreeper.service;

import com.kavinshi.atpsafecreeper.config.SafeCreeperConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.UUID;

public final class CreeperSoundScheduler {
    private static final PriorityQueue<SoundTask> TASKS = new PriorityQueue<>(Comparator.comparingLong(SoundTask::dueTick));
    private static final Map<UUID, Long> ACTIVE_TOKENS = new HashMap<>();
    private static long serverTick;
    private static long nextToken;
    private static boolean active;

    public static void track(Creeper creeper) {
        if (!(creeper.level() instanceof ServerLevel level) || !SafeCreeperConfig.NATURAL_CREEPER_SOUNDS.get()) {
            return;
        }

        active = true;
        schedule(level, creeper, nextDelay(creeper));
    }

    public static void untrack(Creeper creeper) {
        ACTIVE_TOKENS.remove(creeper.getUUID());
    }

    public static void tick(MinecraftServer server) {
        if (!SafeCreeperConfig.NATURAL_CREEPER_SOUNDS.get()) {
            if (active) {
                clear();
            }
            return;
        }

        active = true;
        serverTick++;
        while (!TASKS.isEmpty() && TASKS.peek().dueTick() <= serverTick) {
            SoundTask task = TASKS.poll();
            Long activeToken = ACTIVE_TOKENS.get(task.entityId());
            if (activeToken == null || activeToken.longValue() != task.token()) {
                continue;
            }

            ServerLevel level = server.getLevel(task.dimension());
            Entity entity = level == null ? null : level.getEntity(task.entityId());
            if (!(entity instanceof Creeper creeper) || !creeper.isAlive() || creeper.isRemoved()) {
                ACTIVE_TOKENS.remove(task.entityId());
                continue;
            }

            level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(), SoundEvents.CREEPER_HURT,
                    SoundSource.HOSTILE, 1.0F, 1.0F);
            schedule(level, creeper, nextDelay(creeper));
        }
    }

    public static void clear() {
        TASKS.clear();
        ACTIVE_TOKENS.clear();
        serverTick = 0L;
        nextToken = 0L;
        active = false;
    }

    private static void schedule(ServerLevel level, Creeper creeper, int delayTicks) {
        long token = ++nextToken;
        long dueTick = serverTick + delayTicks;
        ACTIVE_TOKENS.put(creeper.getUUID(), token);
        TASKS.add(new SoundTask(dueTick, token, creeper.getUUID(), level.dimension()));
    }

    private static int nextDelay(Creeper creeper) {
        return 100 + creeper.getRandom().nextInt(100);
    }

    private record SoundTask(long dueTick, long token, UUID entityId, ResourceKey<Level> dimension) {
    }

    private CreeperSoundScheduler() {
    }
}
