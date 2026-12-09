package com.misterd.wpn.block;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.custom.BatteryBlock;
import com.misterd.wpn.block.custom.MastBlock;
import com.misterd.wpn.block.custom.PlugBlock;
import com.misterd.wpn.block.custom.PointBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public class WPNBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(WirelessPowerNetwork.MODID);

    public static final DeferredBlock<Block> CORE = registerBlock("core",
            id -> new Block(machine(id).noOcclusion()));

    public static final DeferredBlock<BatteryBlock> BATTERY = registerBlock("battery",
            id -> new BatteryBlock(machine(id)));

    public static final DeferredBlock<PlugBlock> PLUG = registerBlock("plug",
            id -> new PlugBlock(part(id)));

    public static final DeferredBlock<PointBlock> POINT = registerBlock("point",
            id -> new PointBlock(part(id)));

    public static final DeferredBlock<MastBlock> MAST = registerBlock("mast",
            id -> new MastBlock(machine(id).noOcclusion()));

    public static final DeferredBlock<Block> MAGNETITE_BLOCK = registerBlock("magnetite_block",
            id -> new Block(BlockBehaviour.Properties.of()
                    .setId(key(id))
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(5F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    private static ResourceKey<Block> key(Identifier id) {
        return ResourceKey.create(Registries.BLOCK, id);
    }

    private static BlockBehaviour.Properties machine(Identifier id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_GRAY)
                .strength(3F, 6F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .pushReaction(PushReaction.BLOCK);
    }

    private static BlockBehaviour.Properties part(Identifier id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_GRAY)
                .noOcclusion()
                .strength(0.5F)
                .sound(SoundType.METAL)
                .pushReaction(PushReaction.BLOCK);
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<Identifier, T> factory) {
        return BLOCKS.register(name, factory);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}