package com.kavinshi.atpsafecreeper.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplosionPolicyTest {
    @Test
    void disabledModeLeavesCreepersVanillaForEveryFireworkMode() {
        for (boolean powered : new boolean[]{false, true}) {
            for (FireworkMode fireworkMode : FireworkMode.values()) {
                ExplosionPolicy policy = ExplosionPolicy.forCreeper(
                        CreeperProtectionMode.DISABLED, powered, fireworkMode);
                assertEquals(ExplosionPolicy.VANILLA, policy);
                assertFalse(policy.active());
            }
        }
    }

    @Test
    void allTerrainKeepsEntityDamageAndUsesOnlyRequestedCreeperFireworks() {
        assertEquals(new ExplosionPolicy(true, false, false),
                ExplosionPolicy.forCreeper(CreeperProtectionMode.ALL_TERRAIN, false, FireworkMode.DISABLED));
        assertEquals(new ExplosionPolicy(true, false, true),
                ExplosionPolicy.forCreeper(CreeperProtectionMode.ALL_TERRAIN, false, FireworkMode.CREEPER));
        assertEquals(new ExplosionPolicy(true, false, true),
                ExplosionPolicy.forCreeper(CreeperProtectionMode.ALL_TERRAIN, true,
                        FireworkMode.CREEPER_AND_FIREBALL));
        assertEquals(new ExplosionPolicy(true, false, false),
                ExplosionPolicy.forCreeper(CreeperProtectionMode.ALL_TERRAIN, true, FireworkMode.FIREBALL));
    }

    @Test
    void harmlessClearsBlocksAndEntitiesWithoutSecondaryFireworkDamageSource() {
        for (boolean powered : new boolean[]{false, true}) {
            for (FireworkMode fireworkMode : FireworkMode.values()) {
                assertEquals(new ExplosionPolicy(true, true, false),
                        ExplosionPolicy.forCreeper(CreeperProtectionMode.HARMLESS, powered, fireworkMode));
            }
        }
    }

    @Test
    void selectiveModesRespectPoweredState() {
        assertEquals(new ExplosionPolicy(true, false, false),
                ExplosionPolicy.forCreeper(CreeperProtectionMode.NORMAL_ONLY, false, FireworkMode.DISABLED));
        assertEquals(ExplosionPolicy.VANILLA,
                ExplosionPolicy.forCreeper(CreeperProtectionMode.NORMAL_ONLY, true, FireworkMode.DISABLED));
        assertEquals(ExplosionPolicy.VANILLA,
                ExplosionPolicy.forCreeper(CreeperProtectionMode.POWERED_ONLY, false, FireworkMode.DISABLED));
        assertEquals(new ExplosionPolicy(true, false, false),
                ExplosionPolicy.forCreeper(CreeperProtectionMode.POWERED_ONLY, true, FireworkMode.DISABLED));
    }

    @Test
    void fireballPolicyRequiresProtectionAndFireballFireworkMode() {
        for (FireworkMode fireworkMode : FireworkMode.values()) {
            assertEquals(ExplosionPolicy.VANILLA, ExplosionPolicy.forFireball(false, fireworkMode));
        }

        assertEquals(new ExplosionPolicy(true, false, false),
                ExplosionPolicy.forFireball(true, FireworkMode.DISABLED));
        assertEquals(new ExplosionPolicy(true, false, false),
                ExplosionPolicy.forFireball(true, FireworkMode.CREEPER));
        assertEquals(new ExplosionPolicy(true, false, true),
                ExplosionPolicy.forFireball(true, FireworkMode.CREEPER_AND_FIREBALL));
        assertEquals(new ExplosionPolicy(true, false, true),
                ExplosionPolicy.forFireball(true, FireworkMode.FIREBALL));
        assertTrue(ExplosionPolicy.forFireball(true, FireworkMode.FIREBALL).active());
    }
    @Test
    void everyCreeperModePoweredStateAndFireworkModeProducesConsistentPolicy() {
        for (CreeperProtectionMode protectionMode : CreeperProtectionMode.values()) {
            for (boolean powered : new boolean[]{false, true}) {
                for (FireworkMode fireworkMode : FireworkMode.values()) {
                    ExplosionPolicy policy = ExplosionPolicy.forCreeper(protectionMode, powered, fireworkMode);
                    boolean protectedTerrain = protectionMode.protectsTerrain(powered);
                    assertEquals(protectedTerrain, policy.clearBlocks());
                    assertEquals(protectedTerrain && protectionMode.suppressesEntityDamage(), policy.clearEntities());
                    assertEquals(protectedTerrain && !protectionMode.suppressesEntityDamage()
                                    && fireworkMode.includesCreeper(),
                            policy.spawnFirework());
                    assertEquals(policy.clearBlocks() || policy.clearEntities() || policy.spawnFirework(),
                            policy.active());
                }
            }
        }
    }

}
