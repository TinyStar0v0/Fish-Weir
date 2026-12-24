package com.tinystar.fishweir.data.client;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class FTLangProvider extends LanguageProvider {

    public FTLangProvider(PackOutput output) {
        super(output, FishWeir.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(FishWeir.MOD_ID + ".container.fishtrap", "Fish Weir");
        add("itemGroup.fishweir.main", "Fish Weir");
        addBlock(FTRegistries.FISHTRAP_BLOCK, "Fish Weir");
        add(FishWeir.MOD_ID + ".container.sturdy_fishtrap", "Sturdy Fish Weir");
        addBlock(FTRegistries.STURDY_FISHTRAP_BLOCK, "Sturdy Fish Weir");
        addItem(FTRegistries.SPEED_UPGRADE_1, "Speed Upgrade I");
        addItem(FTRegistries.SPEED_UPGRADE_2, "Speed Upgrade II");
        addItem(FTRegistries.SPEED_UPGRADE_3, "Speed Upgrade III");
        addItem(FTRegistries.LUCK_UPGRADE_1, "Luck of the Sea Upgrade I");
        addItem(FTRegistries.LUCK_UPGRADE_2, "Luck of the Sea Upgrade II");
        addItem(FTRegistries.LUCK_UPGRADE_3, "Luck of the Sea Upgrade III");
        add("item.fishweir.speed_upgrade.desc", "About %s%% less waiting time");
        add("item.fishweir.luck_upgrade.desc", "With an empty bait slot, about %s%% chance to catch treasure");
        add("fishweir.jade.progress", "Progress: %s%% (%s s / %s s)");
        add("fishweir.jade.progress.plain", "Progress: %s%%");
        add("fishweir.jade.active", "Active: %s");
        add("fishweir.jade.active.yes", "Yes");
        add("fishweir.jade.active.no", "No");
        add(FishWeir.MOD_ID + ".jei.fishtrap_fishing", "Fish Weir Fishing");
        add("fishweir.configuration.max_ticks", "Min ticks");
        add("fishweir.configuration.min_ticks", "Max ticks");
        add("fishweir.configuration.chance", "Chance");
        add("fishweir.configuration.enable_full_stack_catch", "Fish Weir catches full stack");
    }

}