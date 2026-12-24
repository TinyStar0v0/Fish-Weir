package com.tinystar.fishweir;

import com.tinystar.fishweir.client.screen.FishtrapScreen;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = FishWeir.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class FishWeirForgeClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(FTRegistries.FISHTRAP_MENU.get(), FishtrapScreen::new);
            ItemBlockRenderTypes.setRenderLayer(FTRegistries.FISHTRAP_BLOCK.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(FTRegistries.STURDY_FISHTRAP_BLOCK.get(), RenderType.cutout());
        });
    }
}