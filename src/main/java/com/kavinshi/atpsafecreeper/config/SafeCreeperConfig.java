package com.kavinshi.atpsafecreeper.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SafeCreeperConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.EnumValue<CreeperProtectionMode> CREEPER_PROTECTION_MODE;
    public static final ForgeConfigSpec.BooleanValue GHAST_FIREBALL_TERRAIN_PROTECTION;
    public static final ForgeConfigSpec.EnumValue<FireworkMode> FIREWORK_MODE;
    public static final ForgeConfigSpec.IntValue POWERED_CREEPER_CHANCE;
    public static final ForgeConfigSpec.BooleanValue NATURAL_CREEPER_SOUNDS;
    public static final ForgeConfigSpec.BooleanValue VISUAL_FIREWORKS_DEAL_DAMAGE;
    public static final ForgeConfigSpec.BooleanValue SUPPRESS_FIREWORK_LAUNCH_SOUND;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("protection");
        CREEPER_PROTECTION_MODE = builder
                .comment(
                        "Creeper explosion handling:",
                        "DISABLED: vanilla behavior.",
                        "ALL_TERRAIN: all creepers keep entity damage but cannot destroy blocks.",
                        "NORMAL_ONLY: only normal creepers protect terrain.",
                        "POWERED_ONLY: only powered creepers protect terrain.",
                        "HARMLESS: all creepers damage neither blocks nor entities.")
                .defineEnum("creeperProtectionMode", CreeperProtectionMode.ALL_TERRAIN);
        GHAST_FIREBALL_TERRAIN_PROTECTION = builder
                .comment("Keep ghast large-fireball entity damage while preventing terrain destruction.")
                .define("ghastFireballTerrainProtection", true);
        builder.pop();

        builder.push("effects");
        FIREWORK_MODE = builder
                .comment(
                        "Explosion firework mode:",
                        "DISABLED, CREEPER, CREEPER_AND_FIREBALL, or FIREBALL.",
                        "Creeper fireworks only occur for explosions whose terrain protection is active.",
                        "Fireball fireworks only occur when ghast fireball terrain protection is active.")
                .defineEnum("fireworkMode", FireworkMode.CREEPER_AND_FIREBALL);
        VISUAL_FIREWORKS_DEAL_DAMAGE = builder
                .comment("When false, fireworks created by this mod are visual-only and cannot damage entities.")
                .define("visualFireworksDealDamage", false);
        SUPPRESS_FIREWORK_LAUNCH_SOUND = builder
                .comment("Mark this mod's firework rockets silent to suppress launch noise. Client sound behavior may vary.")
                .define("suppressFireworkLaunchSound", true);
        NATURAL_CREEPER_SOUNDS = builder
                .comment(
                        "Periodically play the creeper hurt sound from loaded creepers without scanning all entities each tick.",
                        "World-restart setting: toggling it on mid-run schedules only creepers that join afterward",
                        "(e.g. after a world restart or a chunk reload).")
                .worldRestart()
                .define("naturalCreeperSounds", false);
        builder.pop();

        builder.push("spawning");
        POWERED_CREEPER_CHANCE = builder
                .comment(
                        "Percentage chance (0-100) for each first-seen creeper to become powered.",
                        "The one-time marker is stored on the entity, matching the datapack's effective behavior.",
                        "Changing this value requires a world restart and does not reroll existing entities.")
                .worldRestart()
                .defineInRange("poweredCreeperChance", 5, 0, 100);
        builder.pop();

        SPEC = builder.build();
    }

    private SafeCreeperConfig() {
    }
}
