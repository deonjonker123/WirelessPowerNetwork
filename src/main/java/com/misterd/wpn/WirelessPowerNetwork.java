package com.misterd.wpn;

import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.item.WPNCreativeTab;
import com.misterd.wpn.item.WPNItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(WirelessPowerNetwork.MODID)
public class WirelessPowerNetwork {
    public static final String MODID = "wpn";

    public WirelessPowerNetwork(IEventBus modEventBus, ModContainer modContainer) {
        WPNItems.register(modEventBus);
        WPNBlocks.register(modEventBus);
        WPNCreativeTab.register(modEventBus);
    }
}