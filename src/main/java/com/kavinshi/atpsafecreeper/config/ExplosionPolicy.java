package com.kavinshi.atpsafecreeper.config;

/**
 * Immutable decision produced before mutating a Forge explosion event.
 */
public record ExplosionPolicy(boolean clearBlocks, boolean clearEntities, boolean spawnFirework) {
    public static final ExplosionPolicy VANILLA = new ExplosionPolicy(false, false, false);

    public boolean active() {
        return clearBlocks || clearEntities || spawnFirework;
    }

    public static ExplosionPolicy forCreeper(CreeperProtectionMode protectionMode, boolean powered,
                                              FireworkMode fireworkMode) {
        if (!protectionMode.protectsTerrain(powered)) {
            return VANILLA;
        }

        boolean harmless = protectionMode.suppressesEntityDamage();
        return new ExplosionPolicy(true, harmless, !harmless && fireworkMode.includesCreeper());
    }

    public static ExplosionPolicy forFireball(boolean terrainProtection, FireworkMode fireworkMode) {
        if (!terrainProtection) {
            return VANILLA;
        }
        return new ExplosionPolicy(true, false, fireworkMode.includesFireball());
    }
}
