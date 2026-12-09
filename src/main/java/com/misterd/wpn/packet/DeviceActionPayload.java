package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.DeviceEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record DeviceActionPayload(int containerId, ResourceKey<Level> dimension, BlockPos pos, int action) implements CustomPacketPayload {
    public static final Type<DeviceActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "device_action"));

    public static final StreamCodec<ByteBuf, DeviceActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DeviceActionPayload::containerId,
            DeviceEntry.DIMENSION_CODEC, DeviceActionPayload::dimension,
            BlockPos.STREAM_CODEC, DeviceActionPayload::pos,
            ByteBufCodecs.VAR_INT, DeviceActionPayload::action,
            DeviceActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}