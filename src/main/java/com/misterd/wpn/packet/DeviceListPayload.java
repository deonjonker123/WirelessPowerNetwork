package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.DeviceEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

public record DeviceListPayload(int containerId, List<DeviceEntry> devices) implements CustomPacketPayload {
    public static final Type<DeviceListPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "device_list"));

    public static final StreamCodec<ByteBuf, DeviceListPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DeviceListPayload::containerId,
            DeviceEntry.LIST_STREAM_CODEC, DeviceListPayload::devices,
            DeviceListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}