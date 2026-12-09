package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.NetworkEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

public record NetworkListPayload(int containerId, List<NetworkEntry> networks) implements CustomPacketPayload {
    public static final Type<NetworkListPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "network_list"));

    public static final StreamCodec<ByteBuf, NetworkListPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, NetworkListPayload::containerId,
            NetworkEntry.LIST_STREAM_CODEC, NetworkListPayload::networks,
            NetworkListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}