package com.tinystar.fishweir;

import com.tinystar.fishweir.common.registry.FTRegistries;
import com.tinystar.fishweir.data.client.FTBlockStateProvider;
import com.tinystar.fishweir.data.client.FTItemModelProvider;
import com.tinystar.fishweir.data.client.FTLangProvider;
import com.tinystar.fishweir.data.client.FTSpriteSourceProvider;
import com.tinystar.fishweir.data.server.FTRecipeProvider;
import com.tinystar.fishweir.data.server.loot.FTLootTablesProvider;
import com.tinystar.fishweir.data.server.tags.FTBiomeTagsProvider;
import com.tinystar.fishweir.data.server.tags.FTBlockTagsProvider;
import com.tinystar.fishweir.data.server.tags.FTItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@Mod(FishWeir.MOD_ID)
public class FishWeirNeo {

    public FishWeirNeo(IEventBus bus, ModContainer modContainer) {
        FishWeir.init();
        FTConfigNeo.init(modContainer);

        FTNeoforgeImpl.BLOCKS.register(bus);
        FTNeoforgeImpl.ITEMS.register(bus);
        FTNeoforgeImpl.BLOCK_ENTITIES.register(bus);
        FTNeoforgeImpl.MENU.register(bus);
        FTNeoforgeImpl.TABS.register(bus);

        bus.addListener(this::gatherData);
    }

    public void gatherData(GatherDataEvent event) {
        boolean includeClient = event.includeClient();
        boolean includeServer = event.includeServer();
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(includeClient, new FTLangProvider(packOutput));
        generator.addProvider(includeClient, new FTBlockStateProvider(packOutput, fileHelper));
        generator.addProvider(includeClient, new FTItemModelProvider(packOutput, fileHelper));
        generator.addProvider(includeClient, new FTSpriteSourceProvider(packOutput, lookupProvider, fileHelper));

        FTBlockTagsProvider blockTagProvider = new FTBlockTagsProvider(packOutput, lookupProvider, fileHelper);
        generator.addProvider(includeServer, blockTagProvider);
        generator.addProvider(includeServer, new FTItemTagsProvider(packOutput, lookupProvider, blockTagProvider.contentsGetter(), fileHelper));
        generator.addProvider(includeServer, new FTBiomeTagsProvider(packOutput, lookupProvider, fileHelper));
        generator.addProvider(includeServer, new FTLootTablesProvider(packOutput, lookupProvider));
        generator.addProvider(includeServer, new FTRecipeProvider(packOutput, lookupProvider));
    }
}
