package com.misterd.wpn.datagen.custom;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.util.concurrent.CompletableFuture;

public class WPNBlockTagProvider extends BlockTagsProvider {
    public WPNBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, WirelessPowerNetwork.MODID);
    }

    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(WPNBlocks.CORE.get())
                .add(WPNBlocks.BATTERY.get())
                .add(WPNBlocks.PLUG.get())
                .add(WPNBlocks.POINT.get())
                .add(WPNBlocks.MAST.get())
                .add(WPNBlocks.MAGNETITE_BLOCK.get());
    }
}