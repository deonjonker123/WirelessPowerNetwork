package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.NetworkData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record UpdateNetworkPayload(int containerId, String name, int color) implements CustomPacketPayload {
    public static final Type<UpdateNetworkPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "update_network"));

    public static final StreamCodec<ByteBuf, UpdateNetworkPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, UpdateNetworkPayload::containerId,
            ByteBufCodecs.stringUtf8(NetworkData.MAX_NAME_LENGTH), UpdateNetworkPayload::name,
            ByteBufCodecs.INT, UpdateNetworkPayload::color,
            UpdateNetworkPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}