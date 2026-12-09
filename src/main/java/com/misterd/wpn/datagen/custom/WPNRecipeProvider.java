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

        shaped(RecipeCategory.MISC, ferriteCore, 2)
                .pattern("CDC")
                .pattern("DID")
                .pattern("CDC")
                .define('C', Items.COPPER_INGOT)
                .define('D', charged)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_charged_ferrite_dust", has(charged))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, magnetite)
                .pattern("FDF")
                .pattern("DBD")
                .pattern("FDF")
                .define('F', ferriteCore)
                .define('D', charged)
                .define('B', Items.IRON_BLOCK)
                .unlockedBy("has_ferrite_core", has(ferriteCore))
                .save(output);

        shaped(RecipeCategory.MISC, WPNBlocks.CORE.get())
                .pattern("IFI")
                .pattern("MEM")
                .pattern("IFI")
                .define('I', Items.IRON_INGOT)
                .define('F', ferriteCore)
                .define('M', magnetite)
                .define('E', Items.ENDER_EYE)
                .unlockedBy("has_magnetite_block", has(magnetite))
                .save(output);

        shaped(RecipeCategory.MISC, WPNBlocks.BATTERY.get())
                .pattern("IDI")
                .pattern("FRF")
                .pattern("IDI")
                .define('I', Items.IRON_INGOT)
                .define('D', charged)
                .define('F', ferriteCore)
                .define('R', Items.REDSTONE_BLOCK)
                .unlockedBy("has_ferrite_core", has(ferriteCore))
                .save(output);

        shaped(RecipeCategory.MISC, plug, 2)
                .pattern(" F ")
                .pattern("IRI")
                .pattern(" F ")
                .define('F', ferriteCore)
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_ferrite_core", has(ferriteCore))
                .save(output);

        shapeless(RecipeCategory.MISC, point)
                .requires(plug)
                .unlockedBy("has_plug", has(plug))
                .save(output);

        shapeless(RecipeCategory.MISC, plug)
                .requires(point)
                .unlockedBy("has_point", has(point))
                .save(output, "plug_from_point");

        shaped(RecipeCategory.MISC, WPNBlocks.MAST.get())
                .pattern(" L ")
                .pattern("FPF")
                .pattern("IMI")
                .define('L', Items.LIGHTNING_ROD)
                .define('F', ferriteCore)
                .define('P', point)
                .define('I', Items.IRON_INGOT)
                .define('M', magnetite)
                .unlockedBy("has_point", has(point))
                .save(output);

        shaped(RecipeCategory.TOOLS, WPNItems.CONFIGURATOR.get())
                .pattern(" DF")
                .pattern(" SD")
                .pattern("S  ")
                .define('D', charged)
                .define('F', ferriteCore)
                .define('S', Items.STICK)
                .unlockedBy("has_ferrite_core", has(ferriteCore))
                .save(output);
    }
}