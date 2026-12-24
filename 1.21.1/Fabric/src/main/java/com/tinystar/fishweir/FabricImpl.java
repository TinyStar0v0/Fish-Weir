package com.tinystar.fishweir;

import com.tinystar.fishweir.xplat.FTAbstractions;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.apache.commons.lang3.function.TriFunction;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class FabricImpl implements FTAbstractions {

    @Override
    public boolean isDevEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public <B extends Block> Supplier<B> registerBlock(String id, Supplier<B> block) {
        B object = block.get();
        Registry.register(BuiltInRegistries.BLOCK, FishWeir.modPrefix(id), object);
        return () -> object;
    }

    @Override
    public <I extends Item> Supplier<I> registerItem(String id, Supplier<I> item) {
        I object = item.get();
        Registry.register(BuiltInRegistries.ITEM, FishWeir.modPrefix(id), object);
        return () -> object;
    }

    @Override
    public <B extends BlockEntityType<?>> Supplier<B> registerBlockEntityType(String id, Supplier<B> blockentityType) {
        B object = blockentityType.get();
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, FishWeir.modPrefix(id), object);
        return () -> object;
    }

    @Override
    public <M extends MenuType<?>> Supplier<M> registerMenu(String id, Supplier<M> menu) {
        M object = menu.get();
        Registry.register(BuiltInRegistries.MENU, FishWeir.modPrefix(id), object);
        return () -> object;
    }

    @Override
    public Supplier<CreativeModeTab> registerCreativeTab(String id, Consumer<CreativeModeTab.Builder> customizer) {
        // Fabric's own builder registers the group so Fabric API can lay out modded
        // tabs after the vanilla ones (1.21.1 has no automatic ordering in vanilla).
        CreativeModeTab.Builder builder = FabricItemGroup.builder();
        customizer.accept(builder);
        CreativeModeTab tab = builder.build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, FishWeir.modPrefix(id), tab);
        return () -> tab;
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntity(FTAbstractions.BlockEntitySupplier<T> blockEntitySupplier, Block... blocks) {
        return BlockEntityType.Builder.of(blockEntitySupplier::create, blocks).build(null);
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createMenuType(TriFunction<Integer, Inventory, FriendlyByteBuf, T> factory) {
        return FabricMenuTypeExtension.create(factory::apply);
    }
}
