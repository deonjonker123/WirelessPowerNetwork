package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.NetworkData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CreateNetworkPayload(int containerId, String name, int color) implements CustomPacketPayload {
    public static final Type<CreateNetworkPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "create_network"));

    public static final StreamCodec<ByteBuf, CreateNetworkPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CreateNetworkPayload::containerId,
            ByteBufCodecs.stringUtf8(NetworkData.MAX_NAME_LENGTH), CreateNetworkPayload::name,
            ByteBufCodecs.INT, CreateNetworkPayload::color,
            CreateNetworkPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}