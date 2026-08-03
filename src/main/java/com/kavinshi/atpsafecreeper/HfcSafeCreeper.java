package com.kavinshi.atpsafecreeper;

import com.kavinshi.atpsafecreeper.config.SafeCreeperConfig;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(HfcSafeCreeper.MOD_ID)
public final class HfcSafeCreeper {
    public static final String MOD_ID = "hfc_safe_creeper";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HfcSafeCreeper() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SafeCreeperConfig.SPEC, MOD_ID + "-server.toml");
    }
}
