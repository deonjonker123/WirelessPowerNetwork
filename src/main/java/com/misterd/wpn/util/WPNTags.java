package com.misterd.wpn.util;

import com.misterd.wpn.WirelessPowerNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class WPNTags {
    public static class Blocks {
        public static final TagKey<Block> CRUSHER_BASES = create("crusher_bases");
        public static final TagKey<Block> CRUSHER_HEADS = create("crusher_heads");

        private static TagKey<Block> create(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, name));
        }
    }

    public static class Items {
        public static final TagKey<Item> FERRITE_DUSTS = common("dusts/ferrite");
        public static final TagKey<Item> CHARGED_FERRITE_DUSTS = common("dusts/charged_ferrite");

        private static TagKey<Item> common(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", name));
        }
    }
}