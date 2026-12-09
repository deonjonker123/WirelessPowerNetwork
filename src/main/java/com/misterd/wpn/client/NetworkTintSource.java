package com.misterd.wpn.client;

import com.misterd.wpn.block.custom.MastBlock;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class NetworkTintSource implements BlockTintSource {
    @Override
    public int color(BlockState state) {
        return ARGB.opaque(DeviceBlockEntity.UNLINKED_COLOR);
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        BlockPos source = state.getBlock() instanceof MastBlock && state.getValue(MastBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        return level.getBlockEntity(source) instanceof DeviceBlockEntity device ? device.getTintColor() : color(state);
    }
}