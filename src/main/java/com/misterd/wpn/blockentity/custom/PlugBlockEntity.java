package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.blockentity.WPNBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PlugBlockEntity extends DeviceBlockEntity {
    public static final int MAX_TRANSFER = 800_000;

    private final PlugEnergyHandler energyHandler = new PlugEnergyHandler();
    private int buffer;

    public PlugBlockEntity(BlockPos pos, BlockState state) {
        super(WPNBlockEntities.PLUG.get(), pos, state);
    }

    public EnergyHandler getEnergyHandler() {
        return energyHandler;
    }

    @Override
    public int maxLimit() {
        return MAX_TRANSFER;
    }

    public int getBuffer() {
        return buffer;
    }

    public long drain(long amount) {
        int drained = (int) Math.min(amount, buffer);
        if (drained > 0) {
            buffer -= drained;
            addTransferred(drained);
            setChanged();
        }
        return drained;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("buffer", buffer);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        buffer = input.getIntOr("buffer", 0);
    }

    private class PlugEnergyHandler extends SnapshotJournal<Integer> implements EnergyHandler {
        @Override
        public long getAmountAsLong() {
            return buffer;
        }

        @Override
        public long getCapacityAsLong() {
            return getLimit();
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            int accepted = Math.min(amount, getLimit() - buffer);
            if (accepted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            buffer += accepted;
            return accepted;
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        protected Integer createSnapshot() {
            return buffer;
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            buffer = snapshot;
        }

        @Override
        protected void onRootCommit(Integer originalState) {
            setChanged();
        }
    }
}