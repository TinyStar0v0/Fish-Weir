package com.tinystar.fishweir.common.registry;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.blocks.FishtrapBlock;
import com.tinystar.fishweir.common.blocks.FishtrapBlockEntity;
import com.tinystar.fishweir.common.blocks.SturdyFishtrapBlock;
import com.tinystar.fishweir.common.blocks.SturdyFishtrapBlockEntity;
import com.tinystar.fishweir.common.blocks.container.FishtrapMenu;
import com.tinystar.fishweir.common.items.SpeedUpgradeItem;
import com.tinystar.fishweir.common.items.LuckUpgradeItem;
import com.tinystar.fishweir.xplat.FTAbstractions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Supplier;

public class FTRegistries {
    private static final FTAbstractions REG = FishWeir.ABSTRACTIONS;

    public static void init() {}

    public static final Supplier<FishtrapBlock> FISHTRAP_BLOCK = REG.registerBlock("fishtrap", () -> new FishtrapBlock(BlockBehaviour.Properties.of().sound(SoundType.WOOL).mapColor(MapColor.COLOR_BROWN).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final Supplier<BlockItem> FISHTRAP_ITEM = REG.registerItem("fishtrap", () -> new BlockItem(FISHTRAP_BLOCK.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<FishtrapBlockEntity>> FISHTRAP_BE = REG.registerBlockEntityType("fishtrap_block_entity", () -> REG.createBlockEntity(FishtrapBlockEntity::new, FISHTRAP_BLOCK.get()));
    public static final Supplier<MenuType<FishtrapMenu>> FISHTRAP_MENU = REG.registerMenu("fishtrap_menu", () -> REG.createMenuType(FishtrapMenu::new));

    public static final Supplier<SturdyFishtrapBlock> STURDY_FISHTRAP_BLOCK = REG.registerBlock("sturdy_fishtrap", () -> new SturdyFishtrapBlock(BlockBehaviour.Properties.of().sound(SoundType.WOOL).mapColor(MapColor.COLOR_BROWN).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final Supplier<BlockItem> STURDY_FISHTRAP_ITEM = REG.registerItem("sturdy_fishtrap", () -> new BlockItem(STURDY_FISHTRAP_BLOCK.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<SturdyFishtrapBlockEntity>> STURDY_FISHTRAP_BE = REG.registerBlockEntityType("sturdy_fishtrap_block_entity", () -> REG.createBlockEntity(SturdyFishtrapBlockEntity::new, STURDY_FISHTRAP_BLOCK.get()));

    public static final Supplier<SpeedUpgradeItem> SPEED_UPGRADE_1 = REG.registerItem("speed_upgrade_1", () -> new SpeedUpgradeItem(0.10, new Item.Properties()));
    public static final Supplier<SpeedUpgradeItem> SPEED_UPGRADE_2 = REG.registerItem("speed_upgrade_2", () -> new SpeedUpgradeItem(0.15, new Item.Properties()));
    public static final Supplier<SpeedUpgradeItem> SPEED_UPGRADE_3 = REG.registerItem("speed_upgrade_3", () -> new SpeedUpgradeItem(0.20, new Item.Properties()));

    public static final Supplier<LuckUpgradeItem> LUCK_UPGRADE_1 = REG.registerItem("luck_upgrade_1", () -> new LuckUpgradeItem(0.07, new Item.Properties()));
    public static final Supplier<LuckUpgradeItem> LUCK_UPGRADE_2 = REG.registerItem("luck_upgrade_2", () -> new LuckUpgradeItem(0.09, new Item.Properties()));
    public static final Supplier<LuckUpgradeItem> LUCK_UPGRADE_3 = REG.registerItem("luck_upgrade_3", () -> new LuckUpgradeItem(0.12, new Item.Properties()));

    /**
     * The mod's own creative tab: blocks first, then the upgrade items. Declared after
     * every item so loaders that register eagerly (Fabric) already have them, while the
     * icon and contents themselves stay lazy (they run when the creative menu is built).
     */
    public static final Supplier<CreativeModeTab> CREATIVE_TAB = REG.registerCreativeTab("main", builder -> builder
            .title(Component.translatable("itemGroup.fishweir.main"))
            .icon(() -> STURDY_FISHTRAP_ITEM.get().getDefaultInstance())
            .displayItems((params, output) -> {
                output.accept(FISHTRAP_ITEM.get());
                output.accept(STURDY_FISHTRAP_ITEM.get());
                output.accept(SPEED_UPGRADE_1.get());
                output.accept(SPEED_UPGRADE_2.get());
                output.accept(SPEED_UPGRADE_3.get());
                output.accept(LUCK_UPGRADE_1.get());
                output.accept(LUCK_UPGRADE_2.get());
                output.accept(LUCK_UPGRADE_3.get());
            }));
}
