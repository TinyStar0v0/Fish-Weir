package com.tinystar.fishweir.core.registry;

import com.tinystar.fishweir.FishWeir;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = FishWeir.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class FTItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, FishWeir.MOD_ID);

    public static final RegistryObject<BlockItem> FISHTRAP = ITEMS.register("fishtrap", () -> new BlockItem(FTBlocks.FISHTRAP.get(), (new Item.Properties()).tab(CreativeModeTab.TAB_DECORATIONS)));


}
