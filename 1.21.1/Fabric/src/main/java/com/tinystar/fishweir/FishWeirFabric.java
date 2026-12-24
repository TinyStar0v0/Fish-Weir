package com.tinystar.fishweir;

import com.tinystar.fishweir.common.registry.FTRegistries;
import com.tinystar.fishweir.config.FTConfigFabric;
import net.fabricmc.api.ModInitializer;

public class FishWeirFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        // FTRegistries' static init registers blocks, items and the mod's own creative
        // tab through FabricImpl, so no item-group events are needed.
        FishWeir.init();
        FTConfigFabric.setup();
    }
}
