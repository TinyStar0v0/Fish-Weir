package com.tinystar.fishweir.core.registry;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.blocks.FishtrapBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = FishWeir.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class FTBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, FishWeir.MOD_ID);

    public static final RegistryObject<Block> FISHTRAP = BLOCKS.register("fishtrap", () -> new FishtrapBlock(BlockBehaviour.Properties.of(Material.WOOL, MaterialColor.COLOR_BROWN).noOcclusion()));


}
