package com.misterd.wpn.item;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.item.custom.StaticChargeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WPNItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WirelessPowerNetwork.MODID);

    public static final DeferredItem<Item> FERRITE_DUST = ITEMS.registerSimpleItem("ferrite_dust");
    public static final DeferredItem<Item> CHARGED_FERRITE_DUST = ITEMS.registerSimpleItem("charged_ferrite_dust");
    public static final DeferredItem<Item> FERRITE_CORE = ITEMS.registerSimpleItem("ferrite_core");
    public static final DeferredItem<Item> STATIC_CHARGE = ITEMS.registerItem("static_charge",
            props -> new StaticChargeItem(props.stacksTo(16)));
    public static final DeferredItem<Item> CONFIGURATOR = ITEMS.registerItem("configurator",
            props -> new Item(props.stacksTo(1)));

    public static final DeferredItem<BlockItem> CORE = ITEMS.registerSimpleBlockItem(WPNBlocks.CORE);
    public static final DeferredItem<BlockItem> BATTERY = ITEMS.registerSimpleBlockItem(WPNBlocks.BATTERY);
    public static final DeferredItem<BlockItem> PLUG = ITEMS.registerSimpleBlockItem(WPNBlocks.PLUG);
    public static final DeferredItem<BlockItem> POINT = ITEMS.registerSimpleBlockItem(WPNBlocks.POINT);
    public static final DeferredItem<BlockItem> MAST = ITEMS.registerSimpleBlockItem(WPNBlocks.MAST);
    public static final DeferredItem<BlockItem> MAGNETITE_BLOCK = ITEMS.registerSimpleBlockItem(WPNBlocks.MAGNETITE_BLOCK);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}