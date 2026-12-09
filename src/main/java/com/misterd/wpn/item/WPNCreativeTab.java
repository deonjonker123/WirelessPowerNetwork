package com.misterd.wpn.item;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class WPNCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WirelessPowerNetwork.MODID);

    public static final Supplier<CreativeModeTab> WPN = CREATIVE_MODE_TAB.register("wpn_creativetab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(WPNBlocks.CORE.get()))
                    .title(Component.translatable("creativetab.wpn"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(WPNBlocks.CORE);
                        output.accept(WPNBlocks.BATTERY);
                        output.accept(WPNBlocks.PLUG);
                        output.accept(WPNBlocks.POINT);
                        output.accept(WPNBlocks.MAST);
                        output.accept(WPNBlocks.MAGNETITE_BLOCK);

                        output.accept(WPNItems.CONFIGURATOR);
                        output.accept(WPNItems.STATIC_CHARGE);
                        output.accept(WPNItems.FERRITE_DUST);
                        output.accept(WPNItems.CHARGED_FERRITE_DUST);
                        output.accept(WPNItems.FERRITE_CORE);
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}