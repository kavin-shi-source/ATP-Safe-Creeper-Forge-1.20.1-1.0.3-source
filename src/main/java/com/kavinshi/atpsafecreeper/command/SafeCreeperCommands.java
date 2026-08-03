package com.kavinshi.atpsafecreeper.command;

import com.kavinshi.atpsafecreeper.AtpSafeCreeper;
import com.kavinshi.atpsafecreeper.config.SafeCreeperConfig;
import com.kavinshi.atpsafecreeper.migration.LegacyDatapackMigrationService;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AtpSafeCreeper.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SafeCreeperCommands {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("atpsafecreeper")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("status")
                        .executes(context -> showStatus(context.getSource()))));
        dispatcher.register(Commands.literal("atp_sc")
                .requires(source -> source.hasPermission(2))
                .executes(context -> showStatus(context.getSource())));
    }

    private static int showStatus(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("§6ATP Safe Creeper §7(服务端事件版)"), false);
        source.sendSuccess(() -> Component.literal("§7苦力怕防爆：§a" + SafeCreeperConfig.CREEPER_PROTECTION_MODE.get()), false);
        source.sendSuccess(() -> Component.literal("§7恶魂火球地形防爆：§a" + SafeCreeperConfig.GHAST_FIREBALL_TERRAIN_PROTECTION.get()), false);
        source.sendSuccess(() -> Component.literal("§7烟花模式：§a" + SafeCreeperConfig.FIREWORK_MODE.get()), false);
        source.sendSuccess(() -> Component.literal("§7闪电苦力怕概率：§a" + SafeCreeperConfig.POWERED_CREEPER_CHANCE.get() + "%"), false);
        source.sendSuccess(() -> Component.literal("§7苦力怕自然音效：§a" + SafeCreeperConfig.NATURAL_CREEPER_SOUNDS.get()), false);
        source.sendSuccess(() -> Component.literal("§7本次运行已迁移旧苦力怕：§e"
                + LegacyDatapackMigrationService.migratedCreeperCount()), false);
        source.sendSuccess(() -> Component.literal("§7本次运行已清理旧火球追踪实体：§e"
                + LegacyDatapackMigrationService.removedFireballHelperCount()), false);
        return 1;
    }

    private SafeCreeperCommands() {
    }
}
