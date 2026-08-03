package com.kavinshi.atpsafecreeper.migration;

import java.util.Set;

/**
 * Pure migration rules for entities previously modified by the ATP datapack.
 */
public final class LegacyMigrationRules {
    public static final String TERRAIN_PROTECTION_TAG = "sc_environment";
    public static final String HARMLESS_TAG = "sc_no_damage";
    public static final String CANCEL_TAG = "sc_cancel";
    public static final String POWER_ROLL_CHECKED_TAG = "sc_spawn_test";
    public static final String FIREBALL_HELPER_TAG = "sc_fl_fb";

    // Vanilla stores radius 3 for both normal and powered creepers. Powered explosions multiply
    // that value during explosion calculation; persisting 6 would therefore over-amplify them.
    public static final int VANILLA_EXPLOSION_RADIUS = 3;

    private static final Set<String> PROTECTION_TAGS = Set.of(
            TERRAIN_PROTECTION_TAG,
            HARMLESS_TAG,
            CANCEL_TAG
    );

    public static MigrationPlan plan(Set<String> tags) {
        boolean restoreExplosionRadius = tags.stream().anyMatch(PROTECTION_TAGS::contains);
        boolean preservePowerRoll = tags.contains(POWER_ROLL_CHECKED_TAG);
        return new MigrationPlan(restoreExplosionRadius, preservePowerRoll);
    }

    public record MigrationPlan(boolean restoreExplosionRadius, boolean preservePowerRoll) {
        public int restoredExplosionRadius() {
            return VANILLA_EXPLOSION_RADIUS;
        }

        public boolean hasWork() {
            return restoreExplosionRadius || preservePowerRoll;
        }
    }

    private LegacyMigrationRules() {
    }
}
