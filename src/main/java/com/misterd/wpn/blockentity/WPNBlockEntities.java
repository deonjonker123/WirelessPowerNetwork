package com.misterd.wpn.blockentity;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.MastBlockEntity;
import com.misterd.wpn.blockentity.custom.PlugBlockEntity;
import com.misterd.wpn.blockentity.custom.PointBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class WPNBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, WirelessPowerNetwork.MODID);

    public static final Supplier<BlockEntityType<CoreBlockEntity>> CORE = BLOCK_ENTITIES.register("core",
            () -> new BlockEntityType<>(CoreBlockEntity::new, WPNBlocks.CORE.get()));
    public static final Supplier<BlockEntityType<BatteryBlockEntity>> BATTERY = BLOCK_ENTITIES.register("battery",
            () -> new BlockEntityType<>(BatteryBlockEntity::new, WPNBlocks.BATTERY.get()));
    public static final Supplier<BlockEntityType<PlugBlockEntity>> PLUG = BLOCK_ENTITIES.register("plug",
            () -> new BlockEntityType<>(PlugBlockEntity::new, WPNBlocks.PLUG.get()));
    public static final Supplier<BlockEntityType<PointBlockEntity>> POINT = BLOCK_ENTITIES.register("point",
            () -> new BlockEntityType<>(PointBlockEntity::new, WPNBlocks.POINT.get()));
    public static final Supplier<BlockEntityType<MastBlockEntity>> MAST = BLOCK_ENTITIES.register("mast",
            () -> new BlockEntityType<>(MastBlockEntity::new, WPNBlocks.MAST.get()));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
        eventBus.addListener(WPNBlockEntities::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, PLUG.get(), (plug, side) -> plug.getEnergyHandler());
    }
}