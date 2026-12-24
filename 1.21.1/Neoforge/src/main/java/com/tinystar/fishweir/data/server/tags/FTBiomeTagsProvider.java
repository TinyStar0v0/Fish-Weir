package com.tinystar.fishweir.data.server.tags;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.tags.FTBiomeTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class FTBiomeTagsProvider extends BiomeTagsProvider {
    public FTBiomeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookup, FishWeir.MOD_ID, existingFileHelper);
    }

    protected void addTags(HolderLookup.Provider pProvider) {
        // Vanilla aquatic tags are listed explicitly on top of the c: convention tags:
        // Forge 1.21.1 does not ship c:is_aquatic, so river/ocean biomes would otherwise
        // only be covered on loaders that provide the Fabric/NeoForge convention tags.
        tag(FTBiomeTags.CAN_FISHTRAP_FISH)
                .addTag(Tags.Biomes.IS_AQUATIC)
                .addTag(BiomeTags.IS_BEACH)
                .addTag(Tags.Biomes.IS_SWAMP)
                .addTag(BiomeTags.IS_OCEAN)
                .addTag(BiomeTags.IS_RIVER);
    }

}
