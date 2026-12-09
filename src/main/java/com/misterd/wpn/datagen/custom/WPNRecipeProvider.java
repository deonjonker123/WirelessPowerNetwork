package com.misterd.wpn.datagen.custom;

import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.item.WPNItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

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
        ItemLike dust = WPNItems.FERRITE_DUST.get();
        ItemLike charged = WPNItems.CHARGED_FERRITE_DUST.get();
        ItemLike ferriteCore = WPNItems.FERRITE_CORE.get();
        ItemLike magnetite = WPNBlocks.MAGNETITE_BLOCK.get();
        ItemLike plug = WPNBlocks.PLUG.get();
        ItemLike point = WPNBlocks.POINT.get();

        shapeless(RecipeCategory.MISC, WPNItems.STATIC_CHARGE.get(), 4)
                .requires(dust)
                .requires(Items.COPPER_INGOT)
                .requires(Items.ENDER_PEARL)
                .unlockedBy("has_ferrite_dust", has(dust))
                .save(output);

        shaped(RecipeCategory.MISC, ferriteCore, 4)
                .pattern("DCD")
                .pattern("CDC")
                .pattern("DCD")
                .define('C', Items.COPPER_INGOT)
                .define('D', charged)
                .unlockedBy("has_charged_ferrite_dust", has(charged))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, magnetite)
                .pattern("DFD")
                .pattern("FDF")
                .pattern("DFD")
                .define('F', ferriteCore)
                .define('D', charged)
                .unlockedBy("has_ferrite_core", has(ferriteCore))
                .save(output);

        shaped(RecipeCategory.MISC, WPNBlocks.CORE.get())
                .pattern("MFM")
                .pattern("FDF")
                .pattern("MFM")
                .define('D', charged)
                .define('F', ferriteCore)
                .define('M', magnetite)
                .unlockedBy("has_magnetite_block", has(magnetite))
                .save(output);

        shaped(RecipeCategory.MISC, WPNBlocks.BATTERY.get())
                .pattern("MMM")
                .pattern("D D")
                .pattern("MMM")
                .define('M', magnetite)
                .define('D', charged)
                .unlockedBy("has_ferrite_core", has(ferriteCore))
                .save(output);

        shaped(RecipeCategory.MISC, plug)
                .pattern(" F ")
                .pattern("FMF")
                .pattern(" F ")
                .define('F', ferriteCore)
                .define('M', magnetite)
                .unlockedBy("has_ferrite_core", has(ferriteCore))
                .save(output);

        shaped(RecipeCategory.MISC, point)
                .pattern(" F ")
                .pattern("FRF")
                .pattern(" F ")
                .define('F', ferriteCore)
                .define('R', Items.REDSTONE_BLOCK)
                .unlockedBy("has_ferrite_core", has(ferriteCore))
                .save(output);

        shapeless(RecipeCategory.MISC, plug)
                .requires(point)
                .unlockedBy("has_plug", has(plug))
                .save(output, "plug_from_plug");

        shapeless(RecipeCategory.MISC, point)
                .requires(point)
                .unlockedBy("has_point", has(point))
                .save(output, "point_from_point");

        shaped(RecipeCategory.MISC, WPNBlocks.MAST.get())
                .pattern(" L ")
                .pattern("FPF")
                .pattern("DMD")
                .define('L', Items.LIGHTNING_ROD)
                .define('F', ferriteCore)
                .define('P', point)
                .define('D', charged)
                .define('M', magnetite)
                .unlockedBy("has_point", has(point))
                .save(output);
    }
}