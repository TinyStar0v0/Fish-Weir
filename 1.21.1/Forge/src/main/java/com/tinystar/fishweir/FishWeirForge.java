package com.tinystar.fishweir;

import com.tinystar.fishweir.forge.FTForgeImpl;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(FishWeir.MOD_ID)
public class FishWeirForge {

    public FishWeirForge(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();

        FTForgeImpl.BLOCKS.register(modBus);
        FTForgeImpl.ITEMS.register(modBus);
        FTForgeImpl.BLOCK_ENTITIES.register(modBus);
        FTForgeImpl.MENUS.register(modBus);
        FTForgeImpl.TABS.register(modBus);

        context.registerConfig(ModConfig.Type.COMMON, FTConfigForge.SPEC);

        FishWeir.CONFIG = FTConfigForge.INSTANCE;
        FishWeir.init();
    }
}
