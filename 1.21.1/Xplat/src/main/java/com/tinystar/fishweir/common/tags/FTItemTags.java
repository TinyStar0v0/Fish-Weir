package com.tinystar.fishweir.common.tags;

import com.tinystar.fishweir.FishWeir;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class FTItemTags {
    public static final TagKey<Item> FISH_BAIT = TagKey.create(Registries.ITEM, FishWeir.modPrefix("fish_baits"));
    public static final TagKey<Item> BEETROOT = TagKey.create(Registries.ITEM, FishWeir.modPrefix("jei_display_results/minecraft/beetroot"));
    public static final TagKey<Item> BREAD = TagKey.create(Registries.ITEM, FishWeir.modPrefix("jei_display_results/minecraft/bread"));
    public static final TagKey<Item> GOLDEN_CARROT = TagKey.create(Registries.ITEM, FishWeir.modPrefix("jei_display_results/minecraft/golden_carrot"));
    public static final TagKey<Item> MELON_SLICE = TagKey.create(Registries.ITEM, FishWeir.modPrefix("jei_display_results/minecraft/melon_slice"));
    public static final TagKey<Item> SWEET_BERRIES = TagKey.create(Registries.ITEM, FishWeir.modPrefix("jei_display_results/minecraft/sweet_berries"));
    public static final TagKey<Item> AIR = TagKey.create(Registries.ITEM, FishWeir.modPrefix("jei_display_results/minecraft/air"));
    /**
     * Items allowed in the fishtrap upgrade slot (slot 10).
     */
    public static final TagKey<Item> WEIR_UPGRADES = TagKey.create(Registries.ITEM, FishWeir.modPrefix("weir_upgrades"));

}
