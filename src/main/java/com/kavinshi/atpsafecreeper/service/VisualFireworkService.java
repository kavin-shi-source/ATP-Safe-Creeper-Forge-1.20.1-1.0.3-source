package com.kavinshi.atpsafecreeper.service;

import com.kavinshi.atpsafecreeper.HfcSafeCreeper;
import com.kavinshi.atpsafecreeper.config.SafeCreeperConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class VisualFireworkService {
    private static final String VISUAL_FIREWORK_KEY = HfcSafeCreeper.MOD_ID + ".visual_firework";
    private static final String HARMLESS_FIREWORK_KEY = HfcSafeCreeper.MOD_ID + ".harmless_firework";
    private static final int[] COLORS = {
            15790320, 11250603, 4408131, 1973019,
            5320730, 11743532, 15435844, 14602026,
            4312372, 3887386, 2651799, 2437522,
            6719955, 8073150, 12801229, 14188952
    };

    public static void spawn(ServerLevel level, Vec3 position) {
        ItemStack rocketStack = createRocketStack(level);
        FireworkRocketEntity rocket = new FireworkRocketEntity(level, position.x, position.y + 1.0D, position.z, rocketStack);
        rocket.getPersistentData().putBoolean(VISUAL_FIREWORK_KEY, true);
        rocket.getPersistentData().putBoolean(
                HARMLESS_FIREWORK_KEY, !SafeCreeperConfig.VISUAL_FIREWORKS_DEAL_DAMAGE.get());
        rocket.setSilent(SafeCreeperConfig.SUPPRESS_FIREWORK_LAUNCH_SOUND.get());

        if (!level.addFreshEntity(rocket)) {
            HfcSafeCreeper.LOGGER.warn("Failed to add visual firework at {} in {}", position, level.dimension().location());
        }
    }

    public static boolean isVisualFirework(Entity entity) {
        return entity != null
                && entity.getType() == EntityType.FIREWORK_ROCKET
                && entity.getPersistentData().getBoolean(VISUAL_FIREWORK_KEY);
    }

    public static boolean isProtectedVisualFirework(Entity entity) {
        return isVisualFirework(entity)
                && entity.getPersistentData().getBoolean(HARMLESS_FIREWORK_KEY);
    }

    private static ItemStack createRocketStack(ServerLevel level) {
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
        CompoundTag fireworks = stack.getOrCreateTagElement("Fireworks");
        fireworks.putByte("Flight", (byte) 0);

        CompoundTag explosion = new CompoundTag();
        explosion.putByte("Type", (byte) level.random.nextInt(5));
        explosion.putIntArray("Colors", new int[]{COLORS[level.random.nextInt(COLORS.length)]});
        explosion.putBoolean("Flicker", level.random.nextBoolean());
        explosion.putBoolean("Trail", level.random.nextBoolean());

        ListTag explosions = new ListTag();
        explosions.add(explosion);
        fireworks.put("Explosions", explosions);
        return stack;
    }

    private VisualFireworkService() {
    }
}
