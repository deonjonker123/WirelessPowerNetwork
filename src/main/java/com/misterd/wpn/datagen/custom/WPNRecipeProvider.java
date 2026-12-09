package com.misterd.wpn.datagen.custom;

import com.misterd.wpn.item.WPNItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class WPNRecipeProvider extends RecipeProvider {
    public WPNRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
        super(provider, recipeOutput);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> provider) {
            super(packOutput, provider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
            return new WPNRecipeProvider(provider, recipeOutput);
        }

        @Override
        public String getName() {
            return "WPN Recipes";
        }
    }

    @Override
    protected void buildRecipes() {
        shapeless(RecipeCategory.MISC, WPNItems.STATIC_CHARGE.get(), 4)
                .requires(WPNItems.FERRITE_DUST.get())
                .requires(Items.COPPER_INGOT)
                .requires(Items.ENDER_PEARL)
                .unlockedBy("has_ferrite_dust", has(WPNItems.FERRITE_DUST.get()))
                .save(output);
    }
}