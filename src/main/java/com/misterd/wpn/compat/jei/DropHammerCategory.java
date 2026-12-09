package com.misterd.wpn.compat.jei;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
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
import net.minecraft.world.level.block.Blocks;

public class DropHammerCategory extends AbstractRecipeCategory<DropHammerCategory.DropHammerRecipe> {
    public static final IRecipeType<DropHammerRecipe> TYPE = IRecipeType.create(WirelessPowerNetwork.MODID, "drop_hammer", DropHammerRecipe.class);

    public record DropHammerRecipe() {
    }

    public DropHammerCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable("jei.wpn.drop_hammer"), guiHelper.createDrawableItemLike(Blocks.OBSIDIAN), 160, 110);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, DropHammerRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 8, 4).setStandardSlotBackground().add(Blocks.OBSIDIAN);
        builder.addInputSlot(8, 24).setStandardSlotBackground().add(Items.RAW_IRON);
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 8, 44).setStandardSlotBackground().add(Blocks.BEDROCK).add(WPNBlocks.MAGNETITE_BLOCK.get());
        builder.addOutputSlot(64, 24).setOutputSlotBackground().add(WPNItems.FERRITE_DUST.get());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, DropHammerRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(34, 25);
        builder.addText(Component.translatable("jei.wpn.drop_hammer.info"), 152, 42).setPosition(4, 66).setColor(0xFF404040);
    }
}