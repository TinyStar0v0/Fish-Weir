package com.tinystar.fishweir;

import com.mojang.logging.LogUtils;
import com.tinystar.fishweir.common.registry.FTRegistries;
import com.tinystar.fishweir.xplat.FTAbstractions;
import com.tinystar.fishweir.xplat.FTConfig;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.util.ServiceLoader;

public class FishWeir {
    public static final String MOD_ID = "fishweir";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static FTAbstractions ABSTRACTIONS = FishWeir.loadService(FTAbstractions.class);
    public static FTConfig CONFIG;

    public static ResourceLocation modPrefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(FishWeir.MOD_ID, path);
    }

    public static void init() {
        FTRegistries.init();
    }

    public static <T> T loadService(Class<T> clazz) {
        return ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
    }
}
