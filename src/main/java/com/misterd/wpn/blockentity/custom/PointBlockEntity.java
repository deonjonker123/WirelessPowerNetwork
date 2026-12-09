package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.blockentity.WPNBlockEntities;
import com.misterd.wpn.config.WPNConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class PointBlockEntity extends DeviceBlockEntity {
    private final Map<Direction, BlockCapabilityCache<EnergyHandler, @Nullable Direction>> caches = new EnumMap<>(Direction.class);

    public PointBlockEntity(BlockPos pos, BlockState state) {
        super(WPNBlockEntities.POINT.get(), pos, state);
    }

    @Override
    public int maxLimit() {
        return WPNConfig.POINT_MAX_TRANSFER.get();
    }

    public long push(long budget) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        int limit = (int) Math.min(budget, getLimit());
        long pushed = 0;
        for (Direction direction : Direction.values()) {
            if (limit <= 0) {
                break;
            }
            BlockPos target = worldPosition.relative(direction);
            if (!serverLevel.isLoaded(target) || serverLevel.getBlockEntity(target) instanceof DeviceBlockEntity) {
                continue;
            }
            EnergyHandler handler = caches.computeIfAbsent(direction, side -> BlockCapabilityCache.create(Capabilities.Energy.BLOCK, serverLevel, target, side.getOpposite())).getCapability();
            if (handler == null) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = handler.insert(limit, transaction);
                transaction.commit();
                limit -= inserted;
                pushed += inserted;
            }
        }
        addTransferred(pushed);
        return pushed;
    }
}