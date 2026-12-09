package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.component.NetworkLink;
import com.misterd.wpn.component.WPNDataComponents;
import com.misterd.wpn.network.NetworkManager;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public abstract class DeviceBlockEntity extends BlockEntity {
    public static final int UNLINKED_COLOR = 0x3A3A3A;

    private int networkId = -1;
    private int color = UNLINKED_COLOR;
    private boolean online;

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

    public void setOnline(boolean online) {
        if (this.online != online) {
            this.online = online;
            sync();
        }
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

    protected void onLinked() {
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("network", networkId);
        output.putInt("color", color);
        output.putBoolean("online", online);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        networkId = input.getIntOr("network", -1);
        color = input.getIntOr("color", UNLINKED_COLOR);
        online = input.getBooleanOr("online", false);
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
        if (networkId != -1) {
            components.set(WPNDataComponents.NETWORK.get(), new NetworkLink(networkId, color));
        }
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