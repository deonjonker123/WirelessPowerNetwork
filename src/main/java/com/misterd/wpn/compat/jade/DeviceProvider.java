package com.misterd.wpn.compat.jade;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.custom.MastBlock;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.blockentity.custom.MastBlockEntity;
import com.misterd.wpn.network.BatteryCluster;
import com.misterd.wpn.network.NetworkData;
import com.misterd.wpn.network.NetworkManager;
import com.misterd.wpn.network.NetworkStats;
import com.misterd.wpn.network.WPNNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

import java.util.List;

public enum DeviceProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "device");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        Level level = accessor.getLevel();
        DeviceBlockEntity device = device(accessor);
        if (device == null || level.getServer() == null) {
            return;
        }
        data.putBoolean("online", device.isOnline());
        int id = device.getNetworkId();
        if (id != -1) {
            NetworkData networks = NetworkData.get(level.getServer());
            WPNNetwork network = networks.get(id);
            if (network != null) {
                data.putBoolean("linked", true);
                data.putInt("color", device.getColor());
                if (networks.canAccess(accessor.getPlayer().getUUID(), network)) {
                    data.putString("name", network.getName());
                }
            }
        }
        if (device instanceof BatteryBlockEntity) {
            battery(data, level, device.getBlockPos());
        } else if (device instanceof CoreBlockEntity) {
            if (id != -1) {
                data.putLong("stored", NetworkManager.stored(id));
                NetworkStats stats = NetworkManager.stats(id);
                if (stats != null) {
                    data.putLong("in", last(stats.input()));
                    data.putLong("out", last(stats.output()));
                }
            }
        } else {
            data.putLong("transfer", device.getLastTransfer());
            data.putInt("priority", device.getPriority());
            data.putInt("limit", device.getLimit());
            data.putBoolean("bypass", device.isBypassLimit());
            if (device instanceof MastBlockEntity mast) {
                data.putInt("targets", mast.getTargetCount());
                data.putInt("area_x", mast.getExtent(Direction.WEST) + mast.getExtent(Direction.EAST) + 1);
                data.putInt("area_y", mast.getExtent(Direction.DOWN) + mast.getExtent(Direction.UP) + 1);
                data.putInt("area_z", mast.getExtent(Direction.NORTH) + mast.getExtent(Direction.SOUTH) + 1);
            }
        }
    }

    private static void battery(CompoundTag data, Level level, BlockPos pos) {
        List<BatteryBlockEntity> members = BatteryCluster.members(level, pos);
        long stored = 0;
        long transfer = 0;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (BatteryBlockEntity battery : members) {
            stored += battery.getEnergy();
            transfer += battery.getLastTransfer();
            BlockPos at = battery.getBlockPos();
            minX = Math.min(minX, at.getX());
            minY = Math.min(minY, at.getY());
            minZ = Math.min(minZ, at.getZ());
            maxX = Math.max(maxX, at.getX());
            maxY = Math.max(maxY, at.getY());
            maxZ = Math.max(maxZ, at.getZ());
        }
        data.putLong("stored", stored);
        data.putLong("capacity", members.size() * BatteryBlockEntity.capacity());
        data.putLong("transfer", transfer);
        data.putInt("blocks", members.size());
        data.putInt("size_x", members.isEmpty() ? 1 : maxX - minX + 1);
        data.putInt("size_y", members.isEmpty() ? 1 : maxY - minY + 1);
        data.putInt("size_z", members.isEmpty() ? 1 : maxZ - minZ + 1);
    }

    private static @Nullable DeviceBlockEntity device(BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof DeviceBlockEntity device) {
            return device;
        }
        if (accessor.getBlock() instanceof MastBlock && accessor.getBlockState().getValue(MastBlock.HALF) == DoubleBlockHalf.UPPER
                && accessor.getLevel().getBlockEntity(accessor.getPosition().below()) instanceof DeviceBlockEntity device) {
            return device;
        }
        return null;
    }

    private static long last(List<Long> values) {
        return values.isEmpty() ? 0 : values.getLast();
    }
}