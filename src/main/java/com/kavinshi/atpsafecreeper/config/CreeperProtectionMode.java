package com.kavinshi.atpsafecreeper.config;

public enum CreeperProtectionMode {
    DISABLED,
    ALL_TERRAIN,
    NORMAL_ONLY,
    POWERED_ONLY,
    HARMLESS;

    public boolean protectsTerrain(boolean powered) {
        return switch (this) {
            case DISABLED -> false;
            case ALL_TERRAIN, HARMLESS -> true;
            case NORMAL_ONLY -> !powered;
            case POWERED_ONLY -> powered;
        };
    }

    public boolean suppressesEntityDamage() {
        return this == HARMLESS;
    }
}
