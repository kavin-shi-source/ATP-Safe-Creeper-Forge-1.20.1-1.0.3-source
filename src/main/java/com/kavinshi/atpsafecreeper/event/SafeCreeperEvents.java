package com.kavinshi.atpsafecreeper.event;

import com.kavinshi.atpsafecreeper.HfcSafeCreeper;
import com.kavinshi.atpsafecreeper.config.ExplosionPolicy;
import com.kavinshi.atpsafecreeper.config.SafeCreeperConfig;
import com.kavinshi.atpsafecreeper.migration.LegacyDatapackMigrationService;
import com.kavinshi.atpsafecreeper.service.CreeperSoundScheduler;
import com.kavinshi.atpsafecreeper.service.PoweredCreeperService;
import com.kavinshi.atpsafecreeper.service.VisualFireworkService;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HfcSafeCreeper.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SafeCreeperEvents {
    /**
     * Keeps the firework purely visual in the default harmless mode: canceling the rocket's own
     * explosion removes the vanilla explosion sound, block destruction and damage. This also
     * prevents the rocket from carving a terrain crater on top of every protected blast.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onExplosionStart(ExplosionEvent.Start event) {
        if (VisualFireworkService.isVisualFirework(event.getExplosion().getDirectSourceEntity())
                && !SafeCreeperConfig.VISUAL_FIREWORKS_DEAL_DAMAGE.get()) {
            event.setCanceled(true);
        }
    }

    /**
     * Removes protected targets before ordinary handlers inspect the explosion. This prevents
     * downstream logging or protection integrations from treating protected blocks/entities as
     * destroyed while still allowing those integrations to observe the explosion itself.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onExplosionDetonateEarly(ExplosionEvent.Detonate event) {
        if (protectVisualFireworkExplosion(event)) {
            return;
        }
        ExplosionContext context = resolveExplosion(event);
        if (context != null) {
            applyProtection(event, context.policy());
        }
    }

    /**
     * Re-applies the protection after other handlers and creates the optional visual effect once.
     * The second clear closes the common compatibility gap where another handler appends targets.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onExplosionDetonateLate(ExplosionEvent.Detonate event) {
        if (protectVisualFireworkExplosion(event)) {
            return;
        }
        ExplosionContext context = resolveExplosion(event);
        if (context == null) {
            return;
        }

        applyProtection(event, context.policy());
        if (context.policy().spawnFirework()) {
            VisualFireworkService.spawn(context.level(), event.getExplosion().getPosition());
        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) {
            return;
        }

        Entity entity = event.getEntity();
        if (LegacyDatapackMigrationService.isLegacyFireballHelper(entity)) {
            // Give the legacy helper an explicit removal reason before canceling the join. This
            // prevents a canceled chunk-load entity from remaining as an ambiguous, reusable object.
            entity.discard();
            event.setCanceled(true);
            LegacyDatapackMigrationService.recordRemovedFireballHelper(entity);
            return;
        }

        if (entity.getType() == EntityType.CREEPER && entity instanceof Creeper creeper) {
            LegacyDatapackMigrationService.migrateCreeper(creeper);
            PoweredCreeperService.processFirstSeen(creeper);
            CreeperSoundScheduler.track(creeper);
        }
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        if (!event.getLevel().isClientSide && entity.getType() == EntityType.CREEPER && entity instanceof Creeper creeper) {
            CreeperSoundScheduler.untrack(creeper);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        Entity directEntity = event.getSource().getDirectEntity();
        Entity causingEntity = event.getSource().getEntity();
        if (VisualFireworkService.isProtectedVisualFirework(directEntity)
                || VisualFireworkService.isProtectedVisualFirework(causingEntity)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            CreeperSoundScheduler.tick(event.getServer());
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        CreeperSoundScheduler.clear();
        LegacyDatapackMigrationService.resetStatistics();
    }

    private static ExplosionContext resolveExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return null;
        }

        Entity directSource = event.getExplosion().getDirectSourceEntity();
        if (directSource == null) {
            return null;
        }

        ExplosionPolicy policy;
        if (directSource.getType() == EntityType.CREEPER && directSource instanceof Creeper creeper) {
            policy = ExplosionPolicy.forCreeper(
                    SafeCreeperConfig.CREEPER_PROTECTION_MODE.get(), creeper.isPowered(),
                    SafeCreeperConfig.FIREWORK_MODE.get());
        } else if (directSource.getType() == EntityType.FIREBALL && directSource instanceof LargeFireball) {
            policy = ExplosionPolicy.forFireball(
                    SafeCreeperConfig.GHAST_FIREBALL_TERRAIN_PROTECTION.get(),
                    SafeCreeperConfig.FIREWORK_MODE.get());
        } else {
            return null;
        }

        return policy.active() ? new ExplosionContext(level, directSource, policy) : null;
    }

    private static void applyProtection(ExplosionEvent.Detonate event, ExplosionPolicy policy) {
        if (policy.clearBlocks()) {
            event.getAffectedBlocks().clear();
        }
        if (policy.clearEntities()) {
            event.getAffectedEntities().clear();
        }
    }

    /**
     * In damage mode (visualFireworksDealDamage=true) the rocket keeps its vanilla explosion for
     * entity damage, but a protection mod must still never let it carve terrain.
     */
    private static boolean protectVisualFireworkExplosion(ExplosionEvent.Detonate event) {
        if (VisualFireworkService.isVisualFirework(event.getExplosion().getDirectSourceEntity())) {
            event.getAffectedBlocks().clear();
            return true;
        }
        return false;
    }

    private record ExplosionContext(ServerLevel level, Entity directSource, ExplosionPolicy policy) {
    }

    private SafeCreeperEvents() {
    }
}
