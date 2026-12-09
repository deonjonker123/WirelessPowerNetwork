package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.NetworkData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AddMemberPayload(int containerId, String name) implements CustomPacketPayload {
    public static final Type<AddMemberPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "add_member"));

    public static final StreamCodec<ByteBuf, AddMemberPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AddMemberPayload::containerId,
            ByteBufCodecs.stringUtf8(NetworkData.MAX_PLAYER_NAME_LENGTH), AddMemberPayload::name,
            AddMemberPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}