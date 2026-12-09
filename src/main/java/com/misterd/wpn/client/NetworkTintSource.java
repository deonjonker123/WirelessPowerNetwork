package com.misterd.wpn.client;

import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;

public class NetworkTintSource implements BlockTintSource {
    @Override
    public int color(BlockState state) {
        return ARGB.opaque(DeviceBlockEntity.UNLINKED_COLOR);
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DeviceBlockEntity device ? device.getTintColor() : color(state);
    }
}