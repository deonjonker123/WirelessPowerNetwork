package com.misterd.wpn.block.custom;

import com.misterd.wpn.blockentity.custom.PlugBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PlugBlock extends ConnectorBlock {
    private static final VoxelShape NODE = Block.box(4, 4, 4, 12, 12, 12);
    private static final VoxelShape ARM = Shapes.or(Block.box(6, 6, 1, 10, 10, 4), Block.box(4, 4, 0, 12, 12, 1));

    public PlugBlock(Properties properties) {
        super(NODE, ARM, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlugBlockEntity(pos, state);
    }
}