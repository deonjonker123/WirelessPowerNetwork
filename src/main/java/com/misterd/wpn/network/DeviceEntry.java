package com.misterd.wpn.network;

import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.blockentity.custom.MastBlockEntity;
import com.misterd.wpn.blockentity.custom.PlugBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;

public record DeviceEntry(ResourceKey<Level> dimension, BlockPos pos, int type, int count, int priority, int limit, int maxLimit, boolean bypass, boolean chunkLoading, long transfer, long stored, long area) {
    public static final int CORE = 0;
    public static final int PLUG = 1;
    public static final int POINT = 2;
    public static final int BATTERY = 3;
    public static final int MAST = 4;

    public static final StreamCodec<ByteBuf, ResourceKey<Level>> DIMENSION_CODEC = ResourceKey.streamCodec(Registries.DIMENSION);

    public static final StreamCodec<ByteBuf, DeviceEntry> STREAM_CODEC = StreamCodec.of((buf, entry) -> {
        DIMENSION_CODEC.encode(buf, entry.dimension());
        BlockPos.STREAM_CODEC.encode(buf, entry.pos());
        ByteBufCodecs.VAR_INT.encode(buf, entry.type());
        ByteBufCodecs.VAR_INT.encode(buf, entry.count());
        ByteBufCodecs.VAR_INT.encode(buf, entry.priority());
        ByteBufCodecs.VAR_INT.encode(buf, entry.limit());
        ByteBufCodecs.VAR_INT.encode(buf, entry.maxLimit());
        ByteBufCodecs.BOOL.encode(buf, entry.bypass());
        ByteBufCodecs.BOOL.encode(buf, entry.chunkLoading());
        ByteBufCodecs.VAR_LONG.encode(buf, entry.transfer());
        ByteBufCodecs.VAR_LONG.encode(buf, entry.stored());
        ByteBufCodecs.VAR_LONG.encode(buf, entry.area());
    }, buf -> new DeviceEntry(
            DIMENSION_CODEC.decode(buf),
            BlockPos.STREAM_CODEC.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.BOOL.decode(buf),
            ByteBufCodecs.BOOL.decode(buf),
            ByteBufCodecs.VAR_LONG.decode(buf),
            ByteBufCodecs.VAR_LONG.decode(buf),
            ByteBufCodecs.VAR_LONG.decode(buf)));

    public static final StreamCodec<ByteBuf, List<DeviceEntry>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    public static int typeOf(DeviceBlockEntity device) {
        if (device instanceof CoreBlockEntity) {
            return CORE;
        }
        if (device instanceof PlugBlockEntity) {
            return PLUG;
        }
        if (device instanceof BatteryBlockEntity) {
            return BATTERY;
        }
        if (device instanceof MastBlockEntity) {
            return MAST;
        }
        return POINT;
    }

    public static DeviceEntry of(ResourceKey<Level> dimension, DeviceBlockEntity device, int count, long transfer, long stored) {
        return new DeviceEntry(dimension, device.getBlockPos(), typeOf(device), count, device.getPriority(), device.getLimit(), device.maxLimit(), device.isBypassLimit(), device.isChunkLoading(), transfer, stored, device instanceof MastBlockEntity mast ? mast.packedArea() : 0);
    }

    public boolean sameDevice(DeviceEntry other) {
        return dimension.equals(other.dimension) && pos.equals(other.pos);
    }
}