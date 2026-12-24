package com.tinystar.fishweir.common.tags;

import com.tinystar.fishweir.FishWeir;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public class FTBiomeTags {
    public static final TagKey<Biome> CAN_FISHTRAP_FISH = TagKey.create(Registries.BIOME, FishWeir.modPrefix("can_fishtrap_fish"));

}
