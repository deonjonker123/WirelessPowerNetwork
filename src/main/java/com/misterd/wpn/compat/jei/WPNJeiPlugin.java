package com.misterd.wpn.compat.jei;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.item.WPNItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

@JeiPlugin
public class WPNJeiPlugin implements IModPlugin {
    private static final Identifier UID = Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new DropHammerCategory(guiHelper), new LightningChargingCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(DropHammerCategory.TYPE, List.of(new DropHammerCategory.DropHammerRecipe()));
        registration.addRecipes(LightningChargingCategory.TYPE, List.of(new LightningChargingCategory.ChargingRecipe()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(DropHammerCategory.TYPE, Blocks.OBSIDIAN, WPNBlocks.MAGNETITE_BLOCK.get());
        registration.addCraftingStation(LightningChargingCategory.TYPE, Items.LIGHTNING_ROD, Items.CAULDRON, WPNItems.STATIC_CHARGE.get());
    }
}