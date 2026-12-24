package com.tinystar.fishweir.common.integration.jei;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.registry.FTRegistries;
import com.tinystar.fishweir.common.tags.FTItemTags;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class JEIPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID = FishWeir.modPrefix("jei_plugin");
    public static final RecipeType<FishtrapRecipeWrapper> FISHTRAP_RECIPE = RecipeType.create(FishWeir.MOD_ID, "fishtrap_fishing", FishtrapRecipeWrapper.class);

    @Override
    @NotNull
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new FishtrapCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(FISHTRAP_RECIPE, addWrappers());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(FTRegistries.FISHTRAP_ITEM.get()), FISHTRAP_RECIPE);
    }

    public List<FishtrapRecipeWrapper> addWrappers() {
        List<FishtrapRecipeWrapper> list = new ArrayList<>();
        for (ItemStack item : BuiltInRegistries.ITEM.stream().map(ItemStack::new).toList()) {
            if (item.is(FTItemTags.FISH_BAIT)) {
                ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(item.getItem());
                TagKey<Item> outputTag = TagKey.create(Registries.ITEM, FishWeir.modPrefix("jei_display_results/" + registryName.getNamespace() + "/" + registryName.getPath()));
                if (BuiltInRegistries.ITEM.getTag(outputTag).isPresent()) {
                    list.add(new FishtrapRecipeWrapper(item, Ingredient.of(outputTag)));
                }
            }
        }
        return list;
    }
}
