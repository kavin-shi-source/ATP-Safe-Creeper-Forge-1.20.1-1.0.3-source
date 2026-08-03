package com.kavinshi.atpsafecreeper.service;

import com.kavinshi.atpsafecreeper.HfcSafeCreeper;
import com.kavinshi.atpsafecreeper.config.SafeCreeperConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;

public final class PoweredCreeperService {
    private static final String CHECKED_KEY = HfcSafeCreeper.MOD_ID + ".powered_spawn_checked";
    // Marker written by versions that used the old atp_safe_creeper mod id; kept so an upgrade
    // never re-rolls the powered decision for already-checked creepers.
    private static final String LEGACY_CHECKED_KEY = "atp_safe_creeper.powered_spawn_checked";

    public static void processFirstSeen(Creeper creeper) {
        if (creeper.getType() != EntityType.CREEPER || wasChecked(creeper)) {
            return;
        }

        // Mark before evaluating the configured chance so a 0% configuration is still a true
        // one-time decision and changing configuration later cannot retroactively reroll entities.
        markChecked(creeper);
        int chance = SafeCreeperConfig.POWERED_CREEPER_CHANCE.get();
        if (chance <= 0 || creeper.isPowered() || creeper.getRandom().nextInt(100) >= chance) {
            return;
        }

        // Avoids full NBT serialization/reload. Access is opened by the AT file.
        creeper.getEntityData().set(Creeper.DATA_IS_POWERED, true);
    }

    public static void markChecked(Creeper creeper) {
        creeper.getPersistentData().putBoolean(CHECKED_KEY, true);
    }

    public static boolean wasChecked(Creeper creeper) {
        return creeper.getPersistentData().getBoolean(CHECKED_KEY)
                || creeper.getPersistentData().getBoolean(LEGACY_CHECKED_KEY);
    }

    private PoweredCreeperService() {
    }
}
