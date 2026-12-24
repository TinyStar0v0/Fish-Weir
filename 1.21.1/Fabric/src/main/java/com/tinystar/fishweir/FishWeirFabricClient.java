package com.tinystar.fishweir;

import com.tinystar.fishweir.client.screen.FishtrapScreen;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;

public class FishWeirFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(FTRegistries.FISHTRAP_MENU.get(), FishtrapScreen::new);
        BlockRenderLayerMap.INSTANCE.putBlock(FTRegistries.FISHTRAP_BLOCK.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(FTRegistries.STURDY_FISHTRAP_BLOCK.get(), RenderType.cutout());
    }
}
