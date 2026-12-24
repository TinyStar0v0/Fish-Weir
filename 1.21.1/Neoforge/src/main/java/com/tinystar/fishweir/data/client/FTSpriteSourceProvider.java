package com.tinystar.fishweir.data.client;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.blocks.container.FishtrapBaitSlot;
import com.tinystar.fishweir.common.blocks.container.FishtrapMenu;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SpriteSourceProvider;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class FTSpriteSourceProvider extends SpriteSourceProvider {

    public FTSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper fileHelper) {
        super(output, lookupProvider, FishWeir.MOD_ID, fileHelper);
    }

    @Override
    protected void gather() {
        atlas(SpriteSourceProvider.BLOCKS_ATLAS).addSource(new SingleFile(FishtrapBaitSlot.BAIT_ICON, Optional.empty()));
    }
}
