package com.misterd.wpn.datagen.custom;

import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.block.custom.MastBlock;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.Set;

public class WPNLootTableProvider extends BlockLootSubProvider {
    public WPNLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(WPNBlocks.CORE.get());
        dropSelf(WPNBlocks.BATTERY.get());
        dropSelf(WPNBlocks.PLUG.get());
        dropSelf(WPNBlocks.POINT.get());
        dropSelf(WPNBlocks.MAGNETITE_BLOCK.get());
        add(WPNBlocks.MAST.get(), block -> createSinglePropConditionTable(block, MastBlock.HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return WPNBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}