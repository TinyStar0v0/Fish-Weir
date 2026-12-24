package com.tinystar.fishweir;

import com.mojang.logging.LogUtils;
import com.tinystar.fishweir.core.registry.FTBlockEntityType;
import com.tinystar.fishweir.core.registry.FTBlocks;
import com.tinystar.fishweir.core.registry.FTItems;
import com.tinystar.fishweir.core.registry.FTMenuType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(FishWeir.MOD_ID)
public class FishWeir {
    public static final String MOD_ID = "fishweir";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static ResourceLocation modPrefix(String path) {
        return new ResourceLocation(FishWeir.MOD_ID, path);
    }

    public FishWeir() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, FTConfig.COMMON);

        FTBlocks.BLOCKS.register(bus);
        FTBlockEntityType.BLOCK_ENTITY_TYPE.register(bus);
        FTItems.ITEMS.register(bus);
        FTMenuType.MENU.register(bus);

        MinecraftForge.EVENT_BUS.register(this);
    }
}