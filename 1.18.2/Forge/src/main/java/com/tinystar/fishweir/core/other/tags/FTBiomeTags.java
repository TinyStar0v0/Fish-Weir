package com.tinystar.fishweir.core.other.tags;

import com.tinystar.fishweir.FishWeir;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public class FTBiomeTags {
    public static final TagKey<Biome> CAN_FISHTRAP_FISH = TagKey.create(Registry.BIOME_REGISTRY, FishWeir.modPrefix("can_fishtrap_fish"));
}
