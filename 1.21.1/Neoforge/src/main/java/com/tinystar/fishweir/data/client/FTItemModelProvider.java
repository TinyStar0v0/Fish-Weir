package com.tinystar.fishweir.data.client;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.function.Supplier;

import static com.tinystar.fishweir.data.FTDatagenUtil.*;

@SuppressWarnings({"unused", "SameParameterValue"})
public class FTItemModelProvider extends ItemModelProvider {

    public FTItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FishWeir.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicBlockItem(FTRegistries.FISHTRAP_BLOCK);
        basicBlockItem(FTRegistries.STURDY_FISHTRAP_BLOCK);
        modTexturedItem(FTRegistries.SPEED_UPGRADE_1);
        modTexturedItem(FTRegistries.SPEED_UPGRADE_2);
        modTexturedItem(FTRegistries.SPEED_UPGRADE_3);
        modTexturedItem(FTRegistries.LUCK_UPGRADE_1);
        modTexturedItem(FTRegistries.LUCK_UPGRADE_2);
        modTexturedItem(FTRegistries.LUCK_UPGRADE_3);
    }

    private void modTexturedItem(Supplier<? extends Item> item) {
        withExistingParent(name(item.get()), GENERATED).texture(LAYER0, modItemLocation(name(item.get())));
    }

    private void basicBlockItem(Supplier<? extends Block> blockForItem) {
        withExistingParent(name(blockForItem.get()), modBlockLocation(name(blockForItem.get())));
    }

    private void basicItem(Supplier<? extends Item> item) {
        basicItem(item.get());
    }

    private void blockItemWithBlockTexture(Supplier<? extends Block> blockForItem) {
        withExistingParent(name(blockForItem.get()), GENERATED).texture(LAYER0, modBlockLocation(name(blockForItem.get())));
    }

    private void blockItemWithItemTexture(Supplier<? extends Block> blockForItem) {
        basicItem(blockForItem.get().asItem());
    }
}
