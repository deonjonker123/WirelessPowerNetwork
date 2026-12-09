package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.blockentity.WPNBlockEntities;
import com.misterd.wpn.component.WPNDataComponents;
import com.misterd.wpn.config.WPNConfig;
import com.misterd.wpn.network.BatteryCluster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class BatteryBlockEntity extends DeviceBlockEntity {
    public static final long TRANSFER = 10_000;

    private long energy;
    private @Nullable BlockPos clusterOrigin;

    public BatteryBlockEntity(BlockPos pos, BlockState state) {
        super(WPNBlockEntities.BATTERY.get(), pos, state);
    }

    public static long capacity() {
        return WPNConfig.BATTERY_CAPACITY.get();
    }

    public long getEnergy() {
        return energy;
    }

    public void setEnergy(long energy) {
        if (this.energy != energy) {
            this.energy = energy;
            setChanged();
        }
    }

    public long getExtractable() {
        return Math.min(energy, TRANSFER);
    }

    public long getReceivable() {
        return Math.max(0, Math.min(capacity() - energy, TRANSFER));
    }

    public long drain(long amount) {
        long drained = Math.min(amount, getExtractable());
        if (drained > 0) {
            energy -= drained;
            addTransferred(drained);
            setChanged();
        }
        return drained;
    }

    public void receive(long amount) {
        long accepted = Math.min(amount, capacity() - energy);
        if (accepted > 0) {
            energy += accepted;
            addTransferred(accepted);
            setChanged();
        }
    }

    public @Nullable BlockPos getClusterOrigin() {
        return clusterOrigin;
    }

    public void setClusterOrigin(@Nullable BlockPos origin) {
        if (!Objects.equals(clusterOrigin, origin)) {
            clusterOrigin = origin;
            setChanged();
        }
    }

    @Override
    protected void onLinked() {
        if (level != null) {
            BatteryCluster.schedule(level, worldPosition);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("energy", energy);
        if (clusterOrigin != null) {
            output.store("cluster", BlockPos.CODEC, clusterOrigin);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy = input.getLongOr("energy", 0L);
        clusterOrigin = input.read("cluster", BlockPos.CODEC).orElse(null);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        energy = components.getOrDefault(WPNDataComponents.ENERGY.get(), 0L);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (energy > 0) {
            components.set(WPNDataComponents.ENERGY.get(), energy);
        }
    }
}