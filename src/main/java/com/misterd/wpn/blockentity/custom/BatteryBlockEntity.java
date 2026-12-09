package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.blockentity.WPNBlockEntities;
import com.misterd.wpn.component.WPNDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BatteryBlockEntity extends DeviceBlockEntity {
    public static final long CAPACITY = 1_000_000;
    public static final long TRANSFER = 10_000;

    private long energy;

    public BatteryBlockEntity(BlockPos pos, BlockState state) {
        super(WPNBlockEntities.BATTERY.get(), pos, state);
    }

    public long getExtractable() {
        return Math.min(energy, TRANSFER);
    }

    public long getReceivable() {
        return Math.min(CAPACITY - energy, TRANSFER);
    }

    public long drain(long amount) {
        long drained = Math.min(amount, getExtractable());
        if (drained > 0) {
            energy -= drained;
            setChanged();
        }
        return drained;
    }

    public void receive(long amount) {
        if (amount > 0) {
            energy = Math.min(energy + amount, CAPACITY);
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("energy", energy);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy = input.getLongOr("energy", 0L);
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