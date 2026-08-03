package com.kavinshi.atpsafecreeper.migration;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyMigrationRulesTest {
    @Test
    void everyLegacyProtectionTagRestoresVanillaStoredRadius() {
        for (String tag : Set.of(
                LegacyMigrationRules.TERRAIN_PROTECTION_TAG,
                LegacyMigrationRules.HARMLESS_TAG,
                LegacyMigrationRules.CANCEL_TAG)) {
            LegacyMigrationRules.MigrationPlan plan = LegacyMigrationRules.plan(Set.of(tag));
            assertTrue(plan.restoreExplosionRadius());
            assertEquals(3, plan.restoredExplosionRadius());
            assertFalse(plan.preservePowerRoll());
        }
    }

    @Test
    void poweredCreepersAlsoRestoreStoredRadiusThree() {
        // Vanilla doubles powered-creeper explosion power at explosion time; the stored field remains 3.
        LegacyMigrationRules.MigrationPlan plan = LegacyMigrationRules.plan(
                Set.of(LegacyMigrationRules.TERRAIN_PROTECTION_TAG));
        assertEquals(3, plan.restoredExplosionRadius());
    }

    @Test
    void spawnMarkerAloneDoesNotOverwriteCustomRadius() {
        LegacyMigrationRules.MigrationPlan plan = LegacyMigrationRules.plan(
                Set.of(LegacyMigrationRules.POWER_ROLL_CHECKED_TAG));
        assertFalse(plan.restoreExplosionRadius());
        assertTrue(plan.preservePowerRoll());
    }

    @Test
    void mixedLegacyStateRestoresAndPreservesRoll() {
        LegacyMigrationRules.MigrationPlan plan = LegacyMigrationRules.plan(Set.of(
                LegacyMigrationRules.HARMLESS_TAG,
                LegacyMigrationRules.POWER_ROLL_CHECKED_TAG));
        assertTrue(plan.restoreExplosionRadius());
        assertTrue(plan.preservePowerRoll());
        assertTrue(plan.hasWork());
    }

    @Test
    void unrelatedTagsDoNothing() {
        LegacyMigrationRules.MigrationPlan plan = LegacyMigrationRules.plan(Set.of("other_mod:custom"));
        assertFalse(plan.hasWork());
    }
    @Test
    void everyLegacyTagCombinationHasDeterministicMigrationPlan() {
        String[] tags = {
                LegacyMigrationRules.TERRAIN_PROTECTION_TAG,
                LegacyMigrationRules.HARMLESS_TAG,
                LegacyMigrationRules.CANCEL_TAG,
                LegacyMigrationRules.POWER_ROLL_CHECKED_TAG
        };

        for (int mask = 0; mask < (1 << tags.length); mask++) {
            java.util.Set<String> present = new java.util.HashSet<>();
            for (int index = 0; index < tags.length; index++) {
                if ((mask & (1 << index)) != 0) {
                    present.add(tags[index]);
                }
            }

            LegacyMigrationRules.MigrationPlan plan = LegacyMigrationRules.plan(present);
            boolean hasProtectionTag = present.contains(LegacyMigrationRules.TERRAIN_PROTECTION_TAG)
                    || present.contains(LegacyMigrationRules.HARMLESS_TAG)
                    || present.contains(LegacyMigrationRules.CANCEL_TAG);
            boolean hasRollTag = present.contains(LegacyMigrationRules.POWER_ROLL_CHECKED_TAG);
            assertEquals(hasProtectionTag, plan.restoreExplosionRadius());
            assertEquals(hasRollTag, plan.preservePowerRoll());
            assertEquals(hasProtectionTag || hasRollTag, plan.hasWork());
        }
    }

}
