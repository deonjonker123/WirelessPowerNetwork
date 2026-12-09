package com.misterd.wpn.component;

import com.misterd.wpn.WirelessPowerNetwork;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WPNDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, WirelessPowerNetwork.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<NetworkLink>> NETWORK = DATA_COMPONENTS.registerComponentType("network",
            builder -> builder.persistent(NetworkLink.CODEC).networkSynchronized(NetworkLink.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> ENERGY = DATA_COMPONENTS.registerComponentType("energy",
            builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}