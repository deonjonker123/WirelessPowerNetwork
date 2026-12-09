package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.component.NetworkLink;
import com.misterd.wpn.component.WPNDataComponents;
import com.misterd.wpn.network.NetworkData;
import com.misterd.wpn.network.NetworkManager;
import com.misterd.wpn.network.WPNChunkLoading;
import com.misterd.wpn.network.WPNNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public abstract class DeviceBlockEntity extends BlockEntity {
    public static final int UNLINKED_COLOR = 0x3A3A3A;
    public static final int MIN_PRIORITY = -100;
    public static final int MAX_PRIORITY = 100;

    private int networkId = -1;
    private int color = UNLINKED_COLOR;
    private boolean online;
    private int priority;
    private int limit = -1;
    private boolean bypassLimit;
    private boolean chunkLoading;
    private long transferred;
    private long lastTransfer;

    protected DeviceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int getNetworkId() {
        return networkId;
    }

    public boolean isOnline() {
        return online;
    }

    public void link(@Nullable WPNNetwork network) {
        if (level == null || level.isClientSide()) {
            return;
        }
        if (networkId != -1) {
            NetworkManager.remove(this);
        }
        networkId = network == null ? -1 : network.getId();
        color = network == null ? UNLINKED_COLOR : network.getColor();
        online = false;
        if (networkId != -1) {
            NetworkManager.add(this);
        }
        sync();
        onLinked();
    }

    protected void onLinked() {
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        if (this.color != color) {
            this.color = color;
            sync();
        }
    }

    public void setOnline(boolean online) {
        if (this.online != online) {
            this.online = online;
            sync();
        }
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        int clamped = Mth.clamp(priority, MIN_PRIORITY, MAX_PRIORITY);
        if (clamped != this.priority) {
            this.priority = clamped;
            sync();
        }
    }

    public int maxLimit() {
        return 0;
    }

    public int getLimit() {
        if (bypassLimit) {
            return maxLimit();
        }
        return limit < 0 ? maxLimit() : Math.min(limit, maxLimit());
    }

    public void setLimit(int limit) {
        int clamped = Mth.clamp(limit, 0, maxLimit());
        if (clamped != this.limit) {
            this.limit = clamped;
            sync();
        }
    }

    public boolean isBypassLimit() {
        return bypassLimit;
    }

    public void setBypassLimit(boolean bypassLimit) {
        if (this.bypassLimit != bypassLimit) {
            this.bypassLimit = bypassLimit;
            sync();
        }
    }

    public boolean isChunkLoading() {
        return chunkLoading;
    }

    public void setChunkLoading(boolean chunkLoading) {
        if (this.chunkLoading != chunkLoading) {
            this.chunkLoading = chunkLoading;
            WPNChunkLoading.force(level, worldPosition, chunkLoading);
            sync();
        }
    }

    protected void addTransferred(long amount) {
        transferred += amount;
    }

    public void endTick() {
        lastTransfer = transferred;
        transferred = 0;
    }

    public long getLastTransfer() {
        return lastTransfer;
    }

    public int getTintColor() {
        if (networkId == -1) {
            return ARGB.opaque(UNLINKED_COLOR);
        }
        return ARGB.opaque(online ? color : ARGB.scaleRGB(color, 0.35F));
    }

    private void sync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide() && networkId != -1) {
            NetworkManager.add(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide() && networkId != -1) {
            NetworkManager.remove(this);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (chunkLoading) {
            WPNChunkLoading.force(level, pos, false);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("network", networkId);
        output.putInt("color", color);
        output.putBoolean("online", online);
        output.putInt("priority", priority);
        output.putInt("limit", limit);
        output.putBoolean("bypass_limit", bypassLimit);
        output.putBoolean("chunk_loading", chunkLoading);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        networkId = input.getIntOr("network", -1);
        color = input.getIntOr("color", UNLINKED_COLOR);
        online = input.getBooleanOr("online", false);
        priority = input.getIntOr("priority", 0);
        limit = input.getIntOr("limit", -1);
        bypassLimit = input.getBooleanOr("bypass_limit", false);
        chunkLoading = input.getBooleanOr("chunk_loading", false);
        if (level != null && level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        NetworkLink link = components.get(WPNDataComponents.NETWORK.get());
        if (link != null) {
            networkId = link.id();
            color = link.color();
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (networkId == -1) {
            return;
        }
        String name = "";
        if (level != null && level.getServer() != null) {
            WPNNetwork network = NetworkData.get(level.getServer()).get(networkId);
            if (network != null) {
                name = network.getName();
            }
        }
        components.set(WPNDataComponents.NETWORK.get(), new NetworkLink(networkId, color, name));
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}