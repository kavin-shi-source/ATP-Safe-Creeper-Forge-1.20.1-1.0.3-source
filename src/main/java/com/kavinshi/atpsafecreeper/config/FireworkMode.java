package com.kavinshi.atpsafecreeper.config;

public enum FireworkMode {
    DISABLED,
    CREEPER,
    CREEPER_AND_FIREBALL,
    FIREBALL;

    public boolean includesCreeper() {
        return this == CREEPER || this == CREEPER_AND_FIREBALL;
    }

    public boolean includesFireball() {
        return this == FIREBALL || this == CREEPER_AND_FIREBALL;
    }
}
