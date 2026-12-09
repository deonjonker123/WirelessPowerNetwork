package com.misterd.wpn.compat.jade;

import com.misterd.wpn.block.custom.BatteryBlock;
import com.misterd.wpn.block.custom.CoreBlock;
import com.misterd.wpn.block.custom.MastBlock;
import com.misterd.wpn.block.custom.PlugBlock;
import com.misterd.wpn.block.custom.PointBlock;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

import java.util.List;

@WailaPlugin
public class WPNJadePlugin implements IWailaPlugin {
    private static final List<Class<? extends Block>> BLOCKS = List.of(
            CoreBlock.class, BatteryBlock.class, PlugBlock.class, PointBlock.class, MastBlock.class);

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (Class<? extends Block> block : BLOCKS) {
            registration.registerBlockDataProvider(DeviceProvider.INSTANCE, block);
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        for (Class<? extends Block> block : BLOCKS) {
            registration.registerBlockComponent(DeviceTooltipProvider.INSTANCE, block);
        }
    }
}