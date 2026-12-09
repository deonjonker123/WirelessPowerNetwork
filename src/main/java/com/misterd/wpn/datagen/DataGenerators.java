package com.misterd.wpn.datagen;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.datagen.custom.WPNBlockTagProvider;
import com.misterd.wpn.datagen.custom.WPNLootTableProvider;
import com.misterd.wpn.datagen.custom.WPNModelProvider;
import com.misterd.wpn.datagen.custom.WPNRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(true, new LootTableProvider(packOutput, Collections.emptySet(), List.of(new LootTableProvider.SubProviderEntry(WPNLootTableProvider::new, LootContextParamSets.BLOCK)), lookupProvider));
        generator.addProvider(true, new WPNBlockTagProvider(packOutput, lookupProvider));
        generator.addProvider(true, new WPNModelProvider(packOutput));
        generator.addProvider(true, new WPNRecipeProvider.Runner(packOutput, lookupProvider));
    }
}