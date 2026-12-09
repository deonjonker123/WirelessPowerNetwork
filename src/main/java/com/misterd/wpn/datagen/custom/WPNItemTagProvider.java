package com.misterd.wpn.datagen.custom;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.item.WPNItems;
import com.misterd.wpn.util.WPNTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import java.util.concurrent.CompletableFuture;

public class WPNItemTagProvider extends ItemTagsProvider {
    public WPNItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, WirelessPowerNetwork.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(WPNTags.Items.FERRITE_DUSTS).add(WPNItems.FERRITE_DUST.get());
        tag(WPNTags.Items.CHARGED_FERRITE_DUSTS).add(WPNItems.CHARGED_FERRITE_DUST.get());
        tag(Tags.Items.DUSTS)
                .addTag(WPNTags.Items.FERRITE_DUSTS)
                .addTag(WPNTags.Items.CHARGED_FERRITE_DUSTS);
    }
}