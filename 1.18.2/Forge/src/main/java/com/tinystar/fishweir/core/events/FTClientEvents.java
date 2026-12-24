package com.tinystar.fishweir.core.events;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.client.screen.FishtrapScreen;
import com.tinystar.fishweir.common.blocks.container.FishtrapMenu;
import com.tinystar.fishweir.core.registry.FTBlocks;
import com.tinystar.fishweir.core.registry.FTMenuType;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = FishWeir.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class FTClientEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(FTMenuType.FISHTRAP_MENU.get(), FishtrapScreen::new);
            ItemBlockRenderTypes.setRenderLayer(FTBlocks.FISHTRAP.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        if (event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
            event.addSprite(FishtrapMenu.BAIT_ICON);
        }
    }
}