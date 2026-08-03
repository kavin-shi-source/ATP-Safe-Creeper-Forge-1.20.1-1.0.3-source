package com.kavinshi.atpsafecreeper;

import com.kavinshi.atpsafecreeper.config.SafeCreeperConfig;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(AtpSafeCreeper.MOD_ID)
public final class AtpSafeCreeper {
    public static final String MOD_ID = "atp_safe_creeper";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AtpSafeCreeper() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SafeCreeperConfig.SPEC, MOD_ID + "-server.toml");
    }
}
