package com.kavinshi.atpsafecreeper.migration;

import com.kavinshi.atpsafecreeper.service.PoweredCreeperService;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;

import java.util.concurrent.atomic.LongAdder;

/**
 * Performs narrowly-scoped cleanup for persistent entities written by the old datapack.
 */
public final class LegacyDatapackMigrationService {
    private static final LongAdder MIGRATED_CREEPERS = new LongAdder();
    private static final LongAdder REMOVED_FIREBALL_HELPERS = new LongAdder();

    public static void migrateCreeper(Creeper creeper) {
        if (creeper.getType() != EntityType.CREEPER) {
            return;
        }

        LegacyMigrationRules.MigrationPlan plan = LegacyMigrationRules.plan(creeper.getTags());
        if (!plan.hasWork()) {
            return;
        }

        if (plan.restoreExplosionRadius()) {
            // Access is opened by META-INF/accesstransformer.cfg. Only entities carrying
            // the old protection tags are touched, so unrelated custom-radius creepers remain intact.
            creeper.explosionRadius = plan.restoredExplosionRadius();
            creeper.removeEffect(MobEffects.UNLUCK);
        }

        creeper.removeTag(LegacyMigrationRules.TERRAIN_PROTECTION_TAG);
        creeper.removeTag(LegacyMigrationRules.HARMLESS_TAG);
        creeper.removeTag(LegacyMigrationRules.CANCEL_TAG);

        if (plan.preservePowerRoll()) {
            creeper.removeTag(LegacyMigrationRules.POWER_ROLL_CHECKED_TAG);
            PoweredCreeperService.markChecked(creeper);
        }

        MIGRATED_CREEPERS.increment();
    }

    public static boolean isLegacyFireballHelper(Entity entity) {
        if (entity.getType() != EntityType.ARMOR_STAND || !(entity instanceof ArmorStand armorStand)
                || !entity.getTags().contains(LegacyMigrationRules.FIREBALL_HELPER_TAG)) {
            return false;
        }

        return armorStand.isMarker() && armorStand.isSmall() && armorStand.isInvisible()
                && armorStand.isInvulnerable();
    }

    public static void recordRemovedFireballHelper() {
        REMOVED_FIREBALL_HELPERS.increment();
    }

    public static long migratedCreeperCount() {
        return MIGRATED_CREEPERS.sum();
    }

    public static long removedFireballHelperCount() {
        return REMOVED_FIREBALL_HELPERS.sum();
    }

    public static void resetStatistics() {
        MIGRATED_CREEPERS.reset();
        REMOVED_FIREBALL_HELPERS.reset();
    }

    private LegacyDatapackMigrationService() {
    }
}
