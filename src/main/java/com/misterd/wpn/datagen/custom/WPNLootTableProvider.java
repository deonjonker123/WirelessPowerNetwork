package com.misterd.wpn.datagen.custom;

import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.block.custom.MastBlock;
import com.misterd.wpn.component.WPNDataComponents;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Set;

public class WPNLootTableProvider extends BlockLootSubProvider {
    public WPNLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        keepData(WPNBlocks.CORE.get());
        keepData(WPNBlocks.BATTERY.get());
        keepData(WPNBlocks.PLUG.get());
        keepData(WPNBlocks.POINT.get());
        keepMast(WPNBlocks.MAST.get());
        dropSelf(WPNBlocks.MAGNETITE_BLOCK.get());
    }

    private void keepMast(Block block) {
        add(block, b -> LootTable.lootTable().withPool(applyExplosionCondition(b, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(b)
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(b)
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(MastBlock.HALF, DoubleBlockHalf.LOWER)))
                        .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                .include(WPNDataComponents.NETWORK.get()))))));
    }

    private void keepData(Block block) {
        add(block, b -> LootTable.lootTable().withPool(applyExplosionCondition(b, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(b).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                        .include(WPNDataComponents.NETWORK.get())
                        .include(WPNDataComponents.ENERGY.get()))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return WPNBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}