package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.blockentity.WPNBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class CoreBlockEntity extends DeviceBlockEntity {
    public CoreBlockEntity(BlockPos pos, BlockState state) {
        super(WPNBlockEntities.CORE.get(), pos, state);
    }
}