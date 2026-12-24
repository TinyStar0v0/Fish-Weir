package com.tinystar.fishweir;

import com.tinystar.fishweir.client.screen.FishtrapScreen;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = FishWeir.MOD_ID, dist = Dist.CLIENT)
public class FishWeirNeoClient {

    public FishWeirNeoClient(IEventBus bus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        bus.addListener(this::registerScreens);
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(FTRegistries.FISHTRAP_MENU.get(), FishtrapScreen::new);
    }
}
