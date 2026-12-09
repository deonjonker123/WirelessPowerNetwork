package com.misterd.wpn.compat.jei;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.item.WPNItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class LightningChargingCategory extends AbstractRecipeCategory<LightningChargingCategory.ChargingRecipe> {
    public static final IRecipeType<ChargingRecipe> TYPE = IRecipeType.create(WirelessPowerNetwork.MODID, "lightning_charging", ChargingRecipe.class);

    public record ChargingRecipe() {
    }

    public LightningChargingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.wpn.lightning_charging"), guiHelper.createDrawableItemLike(Items.LIGHTNING_ROD), 160, 94);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ChargingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 8, 4).setStandardSlotBackground().add(Items.LIGHTNING_ROD);
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 30, 4).setStandardSlotBackground().add(WPNItems.STATIC_CHARGE.get()).add(Items.TRIDENT);
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 8, 24).setStandardSlotBackground().add(Items.CAULDRON);
        builder.addInputSlot(30, 24).setStandardSlotBackground().add(Items.WATER_BUCKET);
        builder.addInputSlot(52, 24).setStandardSlotBackground().add(WPNItems.FERRITE_DUST.get());
        builder.addOutputSlot(108, 24).setOutputSlotBackground().add(WPNItems.CHARGED_FERRITE_DUST.get());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ChargingRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(78, 25);
        builder.addText(Component.translatable("jei.wpn.lightning_charging.info"), 152, 46).setPosition(4, 46).setColor(0xFF404040);
    }
}