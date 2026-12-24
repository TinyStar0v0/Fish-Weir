package com.tinystar.fishweir.forge;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.xplat.FTAbstractions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.function.TriFunction;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class FTForgeImpl implements FTAbstractions {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, FishWeir.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, FishWeir.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, FishWeir.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, FishWeir.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FishWeir.MOD_ID);

    @Override
    public boolean isDevEnvironment() {
        return !FMLEnvironment.production;
    }

    @Override
    public <B extends Block> Supplier<B> registerBlock(String id, Supplier<B> block) {
        return BLOCKS.register(id, block);
    }

    @Override
    public <I extends Item> Supplier<I> registerItem(String id, Supplier<I> item) {
        return ITEMS.register(id, item);
    }

    @Override
    public <B extends BlockEntityType<?>> Supplier<B> registerBlockEntityType(String id, Supplier<B> blockentityType) {
        return BLOCK_ENTITIES.register(id, blockentityType);
    }

    @Override
    public <M extends MenuType<?>> Supplier<M> registerMenu(String id, Supplier<M> menu) {
        return MENUS.register(id, menu);
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String id, Consumer<CreativeModeTab.Builder> customizer) {
        // Forge patches the no-arg builder() so modded tabs get appended after vanilla ones.
        return TABS.register(id, () -> {
            CreativeModeTab.Builder builder = CreativeModeTab.builder();
            customizer.accept(builder);
            return builder.build();
        });
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntity(BlockEntitySupplier<T> blockEntitySupplier, Block... blocks) {
        return BlockEntityType.Builder.of(blockEntitySupplier::create, blocks).build(null);
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createMenuType(TriFunction<Integer, Inventory, FriendlyByteBuf, T> factory) {
        return IForgeMenuType.create(factory::apply);
    }
}