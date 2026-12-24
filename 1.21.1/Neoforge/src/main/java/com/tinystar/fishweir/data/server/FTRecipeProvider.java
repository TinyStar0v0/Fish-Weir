package com.tinystar.fishweir.data.server;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.integration.FarmersDelight;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@SuppressWarnings("SameParameterValue")
public class FTRecipeProvider extends RecipeProvider {

    public FTRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> pRegistries) {
        super(output, pRegistries);
    }

    @Override
    protected void buildRecipes(RecipeOutput consumer) {
        fishtrapRecipe(FarmersDelight.getCanvas(), Items.STRING, FTRegistries.FISHTRAP_ITEM, consumer);
        sturdyFishtrapRecipe(consumer);
        speedUpgradeRecipe(FTRegistries.SPEED_UPGRADE_1, Items.SUGAR, Items.REDSTONE, Items.IRON_INGOT, consumer);
        speedUpgradeRecipe(FTRegistries.SPEED_UPGRADE_2, Items.SUGAR, FTRegistries.SPEED_UPGRADE_1.get(), Items.GOLD_INGOT, consumer);
        speedUpgradeRecipe(FTRegistries.SPEED_UPGRADE_3, Items.SUGAR, FTRegistries.SPEED_UPGRADE_2.get(), Items.DIAMOND, consumer);
        speedUpgradeRecipe(FTRegistries.LUCK_UPGRADE_1, Items.PRISMARINE_SHARD, Items.LAPIS_LAZULI, Items.IRON_INGOT, consumer);
        speedUpgradeRecipe(FTRegistries.LUCK_UPGRADE_2, Items.PRISMARINE_CRYSTALS, FTRegistries.LUCK_UPGRADE_1.get(), Items.GOLD_INGOT, consumer);
        speedUpgradeRecipe(FTRegistries.LUCK_UPGRADE_3, Items.HEART_OF_THE_SEA, FTRegistries.LUCK_UPGRADE_2.get(), Items.DIAMOND, consumer);
    }

    /** Sturdy fish weir: center fish weir, corners iron ingots, edges iron bars. */
    private static void sturdyFishtrapRecipe(RecipeOutput consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, FTRegistries.STURDY_FISHTRAP_ITEM.get(), 1)
                .define('X', Items.IRON_INGOT)
                .define('B', Items.IRON_BARS)
                .define('#', FTRegistries.FISHTRAP_ITEM.get())
                .pattern("XBX")
                .pattern("B#B")
                .pattern("XBX")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .save(consumer, FishWeir.modPrefix("sturdy_fishtrap"));
    }

    private static void speedUpgradeRecipe(Supplier<? extends ItemLike> result, ItemLike edge, ItemLike center, ItemLike corner, RecipeOutput consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result.get(), 1).define('W', edge).define('C', center).define('Q', corner)
                .pattern("QWQ")
                .pattern("WCW")
                .pattern("QWQ")
                .unlockedBy(getHasName(edge), has(edge))
                .save(consumer, FishWeir.modPrefix(getItemName(result.get())));
    }

    private static void fishtrapRecipe(ItemLike FDIngredient, ItemLike vanillaIngredient, Supplier<? extends ItemLike> result, RecipeOutput consumer) {
        fishtrapShapedBuilder(FDIngredient, result, consumer.withConditions(new ModLoadedCondition(FarmersDelight.FD_MODID)), "_" + FarmersDelight.FD_MODID);
        fishtrapShapedBuilder(vanillaIngredient, result, consumer.withConditions(new NotCondition(new ModLoadedCondition(FarmersDelight.FD_MODID))), "");
    }

    private static void fishtrapShapedBuilder(ItemLike exchangeableIngredient, Supplier<? extends ItemLike> result, RecipeOutput consumer, String optSuffix) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, result.get(), 1).define('X', Items.STICK).define('#', exchangeableIngredient)
                .pattern("X#X")
                .pattern("###")
                .pattern("X#X")
                .unlockedBy(getHasName(exchangeableIngredient), has(exchangeableIngredient))
                .save(consumer, FishWeir.modPrefix(getItemName(result.get()) + optSuffix));
    }
}
