package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.blockentity.WPNBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CoreBlockEntity extends DeviceBlockEntity {
    public static final int FILL_STEPS = 32;
    private static final int ACTIVE_HOLD = 40;

    private int fillStep;
    private boolean active;
    private int activeTimer;

    public CoreBlockEntity(BlockPos pos, BlockState state) {
        super(WPNBlockEntities.CORE.get(), pos, state);
    }

    public float getFill() {
        return fillStep / (float) FILL_STEPS;
    }

    public boolean isActive() {
        return active;
    }

    public void updateDisplay(long stored, long capacity, boolean moving) {
        int step = capacity <= 0 ? 0 : (int) Math.min(FILL_STEPS, Math.round((double) stored / capacity * FILL_STEPS));
        activeTimer = moving ? ACTIVE_HOLD : Math.max(0, activeTimer - 1);
        boolean nowActive = activeTimer > 0;
        if (step != fillStep || nowActive != active) {
            fillStep = step;
            active = nowActive;
            setChanged();
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("display_fill", fillStep);
        output.putBoolean("display_active", active);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fillStep = input.getIntOr("display_fill", 0);
        active = input.getBooleanOr("display_active", false);
    }
}